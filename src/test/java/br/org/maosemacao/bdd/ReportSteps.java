package br.org.maosemacao.bdd;

import br.org.maosemacao.domain.distribuicao.entregas.DeliveryService;
import br.org.maosemacao.domain.distribuicao.prestacaocontas.Report;
import br.org.maosemacao.domain.distribuicao.prestacaocontas.ReportService;
import br.org.maosemacao.domain.estoque.inventario.Item;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import static org.assertj.core.api.Assertions.assertThat;

public class ReportSteps {
    private final Steps data;
    private final ReportService reports;
    private final DeliveryService distribution;
    private Report firstReport;
    private Report latestReport;

    public ReportSteps(Steps data, ReportService reports, DeliveryService distribution) {
        this.data = data;
        this.reports = reports;
        this.distribution = distribution;
    }

    @Dado("que o catálogo está vazio")
    public void emptyCatalog() {
        data.store.delete(Item.class, data.item.id());
    }

    @Dado("doações em kg, g e kit, um ajuste e uma entrega estornada")
    public void reportActivity() {
        var beans = data.inventory.create(data.admin, "Feijão", "kg");
        var kit = data.inventory.create(data.admin, "Kit de higiene", "kit");
        var spices = data.inventory.create(data.admin, "Tempero", "g");
        data.inventory.move(data.admin, data.campaign.id(), beans.id(), 5, "DOACAO", "Mercado");
        data.inventory.move(data.admin, data.campaign.id(), kit.id(), 2, "DOACAO", "Organização parceira");
        data.inventory.move(data.admin, data.campaign.id(), spices.id(), 500, "DOACAO", "Comunidade");
        data.inventory.move(data.admin, data.campaign.id(), data.item.id(), -2, "AJUSTE", "Contagem");
        distribution.deliver(data.admin, data.campaign.id(), beans.id(), 3, "F-1", 2, 2, "VULNERABILIDADE");
        var reversed = distribution.deliver(data.admin, data.campaign.id(), kit.id(), 1, "F-2", 2, 2, "VULNERABILIDADE");
        distribution.reverse(data.admin, reversed.id(), "Devolução");
    }

    @Quando("{ator} salva o relatório {texto}")
    public void save(Volunteer actor, String title) {
        data.attempt(() -> {
            latestReport = reports.save(actor, title);
            if (firstReport == null) firstReport = latestReport;
        });
    }

    @Quando("{ator} exclui o relatório salvo")
    public void delete(Volunteer actor) {
        data.attempt(() -> reports.delete(actor, latestReport.id()));
    }

    @Entao("o relatório salvo contém {string}")
    public void contents(String content) {
        assertThat(data.store.get(Report.class, latestReport.id()).content().lines()).contains(content);
    }

    @Entao("o relatório anterior preserva o seu conteúdo")
    public void snapshot() {
        assertThat(data.store.get(Report.class, firstReport.id())).isEqualTo(firstReport);
        assertThat(latestReport.id()).isNotEqualTo(firstReport.id());
    }

    @Entao("o relatório foi excluído")
    public void removed() {
        assertThat(data.store.all(Report.class)).noneMatch(report -> report.id().equals(latestReport.id()));
    }
}
