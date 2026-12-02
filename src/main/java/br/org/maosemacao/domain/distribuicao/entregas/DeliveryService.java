package br.org.maosemacao.domain.distribuicao.entregas;

import br.org.maosemacao.domain.Rule;
import br.org.maosemacao.domain.campanhas.gestaocampanha.CampaignRepository;
import br.org.maosemacao.domain.estoque.inventario.Item;
import br.org.maosemacao.domain.estoque.inventario.ItemRepository;
import br.org.maosemacao.domain.estoque.inventario.Movement;
import br.org.maosemacao.domain.voluntariado.agenda.ShiftRepository;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import java.time.Clock;
import java.time.LocalDateTime;

public class DeliveryService {
    private final DeliveryRepository deliveries;
    private final CampaignRepository campaigns;
    private final ItemRepository items;
    private final ShiftRepository shifts;
    private final Clock clock;

    public DeliveryService(DeliveryRepository deliveries, CampaignRepository campaigns, ItemRepository items,
                           ShiftRepository shifts, Clock clock) {
        this.deliveries = deliveries;
        this.campaigns = campaigns;
        this.items = items;
        this.shifts = shifts;
        this.clock = clock;
    }

    public Delivery deliver(Volunteer actor, long campaignId, long itemId, int quantity, String beneficiary,
                            int vulnerability, int members, String strategy) {
        campaigns.lockCampaign(campaignId).requirePublished();
        if (!actor.isAdmin()) {
            Rule.require(actor.approved(), "Cadastro ainda não aprovado");
            boolean participates = shifts.registrations().stream().anyMatch(r -> r.volunteerId() == actor.id()
                    && (r.status().equals("INSCRITO") || r.status().equals("PRESENTE"))
                    && shifts.getShift(r.shiftId()).campaignId() == campaignId);
            Rule.require(participates, "É necessário participar desta campanha para registrar entregas");
        }
        Rule.require(quantity > 0, "Quantidade deve ser positiva");
        Rule.require(vulnerability >= 1 && vulnerability <= 5 && members >= 1 && members <= 100,
                "Vulnerabilidade ou número de membros inválido");
        String recipient = Rule.text(beneficiary, 150);
        int priority = PriorityStrategy.named(strategy).score(vulnerability, members);
        Item item = items.lockItem(itemId);
        items.saveItem(item.move(-quantity));
        Delivery delivery = deliveries.saveDelivery(new Delivery(null, campaignId, itemId, quantity, recipient,
                vulnerability, members, priority, "ENTREGUE", LocalDateTime.now(clock), actor.id(), "Entrega registrada"));
        items.saveMovement(new Movement(null, itemId, campaignId, -quantity, "ENTREGA", "Entrega #" + delivery.id(),
                LocalDateTime.now(clock), actor.id()));
        return delivery;
    }

    public Delivery reverse(Volunteer actor, long id, String reason) {
        actor.requireAdmin();
        Delivery original = deliveries.getDelivery(id);
        campaigns.lockCampaign(original.campaignId());
        Delivery delivery = deliveries.lockDelivery(id);
        Rule.require(delivery.status().equals("ENTREGUE"), "Entrega já estornada");
        String why = Rule.text(reason, 500);
        Item item = items.lockItem(delivery.itemId());
        items.saveItem(item.move(delivery.quantity()));
        items.saveMovement(new Movement(null, delivery.itemId(), delivery.campaignId(), delivery.quantity(),
                "ESTORNO", "Estorno #" + id + ": " + why, LocalDateTime.now(clock), actor.id()));
        return deliveries.saveDelivery(new Delivery(id, delivery.campaignId(), delivery.itemId(), delivery.quantity(),
                delivery.beneficiary(), delivery.vulnerability(), delivery.members(), delivery.priority(), "ESTORNADA",
                delivery.createdAt(), delivery.actorId(), why));
    }
}
