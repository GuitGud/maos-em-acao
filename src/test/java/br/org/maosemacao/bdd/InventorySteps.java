package br.org.maosemacao.bdd;

import br.org.maosemacao.domain.estoque.inventario.Item;
import br.org.maosemacao.domain.estoque.inventario.Movement;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import static org.assertj.core.api.Assertions.assertThat;

public class InventorySteps {
    private final Steps data;

    public InventorySteps(Steps data) {
        this.data = data;
    }

    @Quando("{ator} cadastra o item {texto} na unidade {texto}")
    public void create(Volunteer actor, String name, String unit) {
        data.attempt(() -> data.item = data.inventory.create(actor, name, unit));
    }

    @Quando("{ator} movimenta {int} unidades como {string} com motivo {texto}")
    public void move(Volunteer actor, int quantity, String kind, String reason) {
        data.attempt(() -> data.inventory.move(actor, data.campaign.id(), data.item.id(), quantity, kind, reason));
    }

    @Entao("o item do catálogo é {string} na unidade {string}")
    public void item(String name, String unit) {
        Item stored = data.store.get(Item.class, data.item.id());
        assertThat(stored.name()).isEqualTo(name);
        assertThat(stored.unit()).isEqualTo(unit);
    }

    @Entao("o estoque deve ser {int}")
    public void balance(int expected) {
        assertThat(data.store.get(Item.class, data.item.id()).balance()).isEqualTo(expected);
    }

    @Entao("o histórico registra {int} unidades como {string} com motivo {string}")
    public void movement(int quantity, String kind, String reason) {
        assertThat(data.store.all(Movement.class)).filteredOn(m -> m.itemId() == data.item.id()
                && m.campaignId() == data.campaign.id() && m.kind().equals(kind))
                .singleElement().satisfies(m -> {
                    assertThat(m.quantity()).isEqualTo(quantity);
                    assertThat(m.reason()).isEqualTo(reason);
                    assertThat(m.actorId()).isEqualTo(data.admin.id());
                    assertThat(m.createdAt()).isEqualTo(data.time.now());
                });
    }
}
