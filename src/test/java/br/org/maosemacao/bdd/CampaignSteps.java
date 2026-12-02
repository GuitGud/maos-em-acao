package br.org.maosemacao.bdd;

import br.org.maosemacao.domain.campanhas.gestaocampanha.Campaign;
import br.org.maosemacao.domain.campanhas.gestaocampanha.Need;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import static org.assertj.core.api.Assertions.assertThat;

public class CampaignSteps {
    private final Steps data;

    public CampaignSteps(Steps data) {
        this.data = data;
    }

    @Quando("{ator} cria uma campanha de nome {texto} e descrição {texto}")
    public void create(Volunteer actor, String name, String description) {
        data.attempt(() -> data.campaign = data.campaigns.create(actor, name, description));
    }

    @Quando("{ator} edita a campanha para {string}")
    public void edit(Volunteer actor, String name) {
        data.attempt(() -> data.campaign = data.campaigns.edit(actor, data.campaign.id(), name, "Novo objetivo"));
    }

    @Quando("{ator} define a meta do item em {int} unidades")
    public void setNeed(Volunteer actor, int target) {
        data.attempt(() -> data.campaigns.setNeed(actor, data.campaign.id(), data.item.id(), target));
    }

    @Quando("a gestão define uma meta para um item ausente")
    public void missingItem() {
        data.attempt(() -> data.campaigns.setNeed(data.admin, data.campaign.id(), -1, 20));
    }

    @Quando("{ator} publica a campanha")
    public void publish(Volunteer actor) {
        data.attempt(() -> data.campaign = data.campaigns.publish(actor, data.campaign.id()));
    }

    @Quando("{ator} encerra a campanha")
    public void close(Volunteer actor) {
        data.attempt(() -> data.campaign = data.campaigns.close(actor, data.campaign.id()));
    }

    @Dado("uma campanha encerrada")
    public void closed() {
        data.publishCampaign();
        data.campaign = data.campaigns.close(data.admin, data.campaign.id());
    }

    @Entao("a campanha está {string}")
    public void status(String expected) {
        assertThat(data.store.get(Campaign.class, data.campaign.id()).status()).isEqualTo(expected);
    }

    @Entao("a campanha tem o nome {string}")
    public void name(String expected) {
        assertThat(data.store.get(Campaign.class, data.campaign.id()).name()).isEqualTo(expected);
    }

    @Entao("há uma única necessidade para o item com meta de {int} unidades")
    public void need(int target) {
        assertThat(data.store.all(Need.class)).filteredOn(n -> n.campaignId() == data.campaign.id()
                && n.itemId() == data.item.id()).singleElement().extracting(Need::target).isEqualTo(target);
    }
}
