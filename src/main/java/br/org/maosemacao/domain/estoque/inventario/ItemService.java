package br.org.maosemacao.domain.estoque.inventario;

import br.org.maosemacao.domain.Rule;
import br.org.maosemacao.domain.campanhas.gestaocampanha.CampaignRepository;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import java.time.Clock;
import java.time.LocalDateTime;

public class ItemService {
    private final ItemRepository items;
    private final CampaignRepository campaigns;
    private final Clock clock;

    public ItemService(ItemRepository items, CampaignRepository campaigns, Clock clock) {
        this.items = items;
        this.campaigns = campaigns;
        this.clock = clock;
    }

    public Item create(Volunteer actor, String name, String unit) {
        actor.requireAdmin();
        String normalized = Rule.text(name, 100);
        Rule.require(items.items().stream().noneMatch(i -> i.name().equalsIgnoreCase(normalized)), "Item já cadastrado");
        return items.saveItem(new Item(null, normalized, Rule.text(unit, 30), 0));
    }

    public Movement move(Volunteer actor, long campaignId, long itemId, int quantity, String kind, String reason) {
        actor.requireAdmin();
        campaigns.lockCampaign(campaignId).requirePublished();
        Rule.require("DOACAO".equals(kind) || "AJUSTE".equals(kind), "Tipo de movimentação inválido");
        Rule.require(!kind.equals("DOACAO") || quantity > 0, "Doação deve ser positiva");
        Item item = items.lockItem(itemId);
        items.saveItem(item.move(quantity));
        return items.saveMovement(new Movement(null, itemId, campaignId, quantity, kind, Rule.text(reason, 500),
                LocalDateTime.now(clock), actor.id()));
    }
}
