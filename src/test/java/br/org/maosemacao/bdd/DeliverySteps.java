package br.org.maosemacao.bdd;

import br.org.maosemacao.domain.distribuicao.entregas.Delivery;
import br.org.maosemacao.domain.distribuicao.entregas.DeliveryService;
import br.org.maosemacao.domain.estoque.inventario.Movement;
import br.org.maosemacao.domain.voluntariado.agenda.ShiftService;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import static org.assertj.core.api.Assertions.assertThat;

public class DeliverySteps {
    private final Steps data;
    private final DeliveryService deliveries;
    private final ShiftService agenda;

    public DeliverySteps(Steps data, DeliveryService deliveries, ShiftService agenda) {
        this.data = data;
        this.deliveries = deliveries;
        this.agenda = agenda;
    }

    @Dado("outra campanha publicada para o mesmo item")
    public void otherPublishedCampaign() {
        data.campaign = data.campaigns.create(data.admin, "Segunda campanha", "Arrecadação");
        data.publishCampaign();
    }

    @Dado("que o voluntário participa apenas de outra campanha")
    public void participatesElsewhere() {
        var otherCampaign = data.campaigns.create(data.admin, "Segunda campanha", "Arrecadação");
        data.campaigns.setNeed(data.admin, otherCampaign.id(), data.item.id(), 20);
        data.campaigns.publish(data.admin, otherCampaign.id());
        var start = data.time.now().plusDays(1);
        var shift = agenda.create(data.admin, otherCampaign.id(), "Separação", start, start.plusHours(2), 3);
        agenda.enroll(data.volunteer, shift.id());
    }

    @Quando("{ator} registra uma entrega de {int} unidade(s)")
    public void deliver(Volunteer actor, int quantity) {
        deliver(actor, quantity, "FAM-001", 3, 4, "VULNERABILIDADE");
    }

    @Quando("{ator} registra entrega de {int} unidades para {texto} com vulnerabilidade {int}, {int} membros e critério {string}")
    public void deliver(Volunteer actor, int quantity, String destination, int vulnerability, int members, String strategy) {
        data.attempt(() -> data.delivery = deliveries.deliver(actor, data.campaign.id(), data.item.id(), quantity,
                destination, vulnerability, members, strategy));
    }

    @Quando("{ator} estorna a entrega com motivo {texto}")
    public void reverse(Volunteer actor, String reason) {
        data.attempt(() -> data.delivery = deliveries.reverse(actor, data.delivery.id(), reason));
    }

    @Entao("a entrega fica {string}")
    public void deliveryStatus(String expected) {
        assertThat(data.store.get(Delivery.class, data.delivery.id()).status()).isEqualTo(expected);
    }

    @Entao("a entrega preserva o destinatário {string} e a pontuação {int}")
    public void recipientAndPriority(String beneficiary, int priority) {
        var delivery = data.store.get(Delivery.class, data.delivery.id());
        assertThat(delivery.beneficiary()).isEqualTo(beneficiary);
        assertThat(delivery.priority()).isEqualTo(priority);
    }

    @Entao("não há entrega nem baixa registrada")
    public void noDelivery() {
        assertThat(data.store.all(Delivery.class)).isEmpty();
        assertThat(data.store.all(Movement.class)).noneMatch(m -> m.kind().equals("ENTREGA"));
    }

    @Entao("há uma única movimentação de {int} unidades do tipo {string} vinculada à mesma entrega")
    public void deliveryMovement(int quantity, String kind) {
        assertThat(data.store.all(Movement.class)).filteredOn(m -> m.kind().equals(kind))
                .singleElement().satisfies(m -> {
                    assertThat(m.campaignId()).isEqualTo(data.campaign.id());
                    assertThat(m.itemId()).isEqualTo(data.item.id());
                    assertThat(m.quantity()).isEqualTo(quantity);
                    assertThat(m.reason()).contains("#" + data.delivery.id());
                });
    }
}
