package br.org.maosemacao.bdd;

import br.org.maosemacao.application.Store;
import br.org.maosemacao.domain.Rule;
import br.org.maosemacao.domain.campanhas.gestaocampanha.Campaign;
import br.org.maosemacao.domain.campanhas.gestaocampanha.CampaignService;
import br.org.maosemacao.domain.distribuicao.entregas.Delivery;
import br.org.maosemacao.domain.estoque.inventario.Item;
import br.org.maosemacao.domain.estoque.inventario.ItemService;
import br.org.maosemacao.domain.voluntariado.agenda.Registration;
import br.org.maosemacao.domain.voluntariado.agenda.Shift;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.ParameterType;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import static org.assertj.core.api.Assertions.assertThat;

@CucumberContextConfiguration
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(BddTestConfiguration.class)
public class Steps {
    @Autowired Store store;
    @Autowired CampaignService campaigns;
    @Autowired ItemService inventory;
    @Autowired BddTestConfiguration.ScenarioTime time;
    @Autowired PlatformTransactionManager transactions;

    Volunteer admin;
    Volunteer volunteer;
    Volunteer other;
    Campaign campaign;
    Item item;
    Shift shift;
    Registration registration;
    Delivery delivery;

    private TransactionStatus transaction;
    private Rule failure;

    @Before
    public void prepare() {
        transaction = transactions.getTransaction(new DefaultTransactionDefinition());
        admin = store.save(new Volunteer(null, "Gestora", "bdd-admin@test.local", "hash", true, "ADMIN"));
        volunteer = store.save(new Volunteer(null, "Ana", "bdd-ana@test.local", "hash", true, "VOLUNTEER"));
        other = store.save(new Volunteer(null, "Bia", "bdd-bia@test.local", "hash", true, "VOLUNTEER"));
        campaign = campaigns.create(admin, "Campanha BDD", "Arrecadação comunitária");
        item = inventory.create(admin, "Arroz BDD", "kg");
    }

    @After
    public void cleanUp() {
        try {
            if (transaction != null) transactions.rollback(transaction);
        } finally {
            time.reset();
        }
    }

    @ParameterType("a gestão|o voluntário|a outra voluntária")
    public Volunteer ator(String description) {
        return switch (description) {
            case "a gestão" -> admin;
            case "o voluntário" -> volunteer;
            case "a outra voluntária" -> other;
            default -> throw new IllegalArgumentException(description);
        };
    }

    @ParameterType("\"([^\"]*)\"|um texto de ([0-9]+) caracteres")
    public String texto(String literal, String length) {
        return literal != null ? literal : "a".repeat(Integer.parseInt(length));
    }

    @Dado("uma campanha publicada")
    public void publishCampaign() {
        campaigns.setNeed(admin, campaign.id(), item.id(), 100);
        campaign = campaigns.publish(admin, campaign.id());
    }

    @Dado("uma campanha publicada com estoque de {int} unidades")
    public void publishedWithStock(int quantity) {
        publishCampaign();
        if (quantity > 0) inventory.move(admin, campaign.id(), item.id(), quantity, "DOACAO", "Comunidade");
    }

    @Dado("um voluntário com cadastro pendente")
    public void pendingVolunteer() {
        volunteer = store.save(new Volunteer(volunteer.id(), volunteer.name(), volunteer.email(),
                volunteer.passwordHash(), false, volunteer.role()));
    }

    void attempt(Runnable action) {
        failure = null;
        try {
            action.run();
        } catch (Rule error) {
            failure = error;
        }
    }

    @Entao("a operação deve ser concluída")
    public void succeeded() {
        assertThat(failure).isNull();
    }

    @Entao("a operação deve ser recusada com {string}")
    public void refused(String message) {
        assertThat(failure).isNotNull().hasMessageContaining(message);
    }

    @Entao("o acesso deve ser negado")
    public void denied() {
        assertThat(failure).isNotNull();
        assertThat(failure.status()).isEqualTo(403);
    }
}
