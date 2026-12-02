package br.org.maosemacao;
import br.org.maosemacao.application.Store;
import br.org.maosemacao.domain.Rule;
import br.org.maosemacao.domain.campanhas.gestaocampanha.Campaign;
import br.org.maosemacao.domain.campanhas.gestaocampanha.CampaignService;
import br.org.maosemacao.domain.campanhas.gestaocampanha.Need;
import br.org.maosemacao.domain.comunicacao.caixaentrada.Notification;
import br.org.maosemacao.domain.comunicacao.caixaentrada.NotificationService;
import br.org.maosemacao.domain.distribuicao.entregas.Delivery;
import br.org.maosemacao.domain.distribuicao.entregas.DeliveryService;
import br.org.maosemacao.domain.distribuicao.prestacaocontas.Report;
import br.org.maosemacao.domain.distribuicao.prestacaocontas.ReportService;
import br.org.maosemacao.domain.estoque.inventario.Item;
import br.org.maosemacao.domain.estoque.inventario.ItemService;
import br.org.maosemacao.domain.estoque.inventario.Movement;
import br.org.maosemacao.domain.voluntariado.agenda.Registration;
import br.org.maosemacao.domain.voluntariado.agenda.Shift;
import br.org.maosemacao.domain.voluntariado.agenda.ShiftService;
import br.org.maosemacao.domain.voluntariado.avaliacoes.FeedbackService;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import br.org.maosemacao.domain.voluntariado.pessoas.VolunteerService;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.junit.jupiter.api.*;
import java.time.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Import(TestConfiguration.class) @Transactional
class ApplicationTest {
    @Autowired CampaignService campaigns;
    @Autowired ItemService inventory;
    @Autowired VolunteerService people;
    @Autowired ShiftService agenda;
    @Autowired DeliveryService distribution;
    @Autowired NotificationService inbox;
    @Autowired FeedbackService reviews;
    @Autowired ReportService reporting;
    @Autowired Store store; @Autowired MockMvc mvc; @Autowired PasswordEncoder passwords;
    Volunteer admin,vol,other;Campaign campaign;Item item;Shift shift;
    @BeforeEach void setup() {
        admin=store.save(new Volunteer(null,"Gestora","gestor@test.local",passwords.encode("GestorSenha123!"),true,"ADMIN"));
        vol=store.save(new Volunteer(null,"Ana","ana@test.local",passwords.encode("Voluntario123!"),true,"VOLUNTEER"));
        other=store.save(new Volunteer(null,"Bia","bia@test.local",passwords.encode("Voluntario123!"),false,"VOLUNTEER"));
        campaign=campaigns.create(admin,"Alimentos","Distribuição de alimentos");item=inventory.create(admin,"Arroz","kg");
        campaigns.setNeed(admin,campaign.id(),item.id(),100);campaign=campaigns.publish(admin,campaign.id());
        shift=agenda.create(admin,campaign.id(),"Coleta",LocalDateTime.of(2030,1,2,12,0),LocalDateTime.of(2030,1,2,15,0),1);
    }
    @Test void donationsAdjustmentsAndReversalKeepLedger() {
        inventory.move(admin,campaign.id(),item.id(),20,"DOACAO","Mercado");
        var d=distribution.deliver(admin,campaign.id(),item.id(),7,"F-001",5,4,"VULNERABILIDADE");
        assertThat(store.get(Item.class,item.id()).balance()).isEqualTo(13);
        distribution.reverse(admin,d.id(),"Devolução integral");
        assertThat(store.get(Item.class,item.id()).balance()).isEqualTo(20);
        assertThat(store.all(Movement.class).stream().mapToInt(Movement::quantity).sum()).isEqualTo(20);
        assertThatThrownBy(()->distribution.reverse(admin,d.id(),"Repetição")).hasMessageContaining("já estornada");
    }
    @Test void insufficientStockDoesNotCreateDelivery() {
        inventory.move(admin,campaign.id(),item.id(),2,"DOACAO","Mercado");
        assertThatThrownBy(()->distribution.deliver(admin,campaign.id(),item.id(),3,"F-01",1,2,"VULNERABILIDADE")).hasMessageContaining("insuficiente");
        assertThat(store.all(Delivery.class)).isEmpty();assertThat(store.get(Item.class,item.id()).balance()).isEqualTo(2);
    }
    @Test void capacityDuplicateCancellationAndReentry() {
        var r=agenda.enroll(vol,shift.id());
        assertThatThrownBy(()->agenda.enroll(vol,shift.id())).isInstanceOf(Rule.class);
        people.approve(admin,other.id());
        assertThatThrownBy(()->agenda.enroll(other,shift.id())).hasMessageContaining("lotado");
        agenda.cancelRegistration(vol,r.id());var again=agenda.enroll(vol,shift.id());
        assertThat(again.id()).isEqualTo(r.id());assertThat(again.status()).isEqualTo("INSCRITO");
    }
    @Test void pendingVolunteerCannotEnroll() { assertThatThrownBy(()->agenda.enroll(other,shift.id())).hasMessageContaining("aprovado"); }
    @Test void overlappingShiftsAreRejected() {
        agenda.enroll(vol,shift.id());var second=agenda.create(admin,campaign.id(),"Distribuição",shift.startsAt().plusHours(1),shift.endsAt().plusHours(1),4);
        assertThatThrownBy(()->agenda.enroll(vol,second.id())).hasMessageContaining("Conflito");
    }
    @Test void shiftChangeAndCampaignChangeNotifyParticipants() {
        agenda.enroll(vol,shift.id());agenda.edit(admin,shift.id(),"Novo local",shift.startsAt(),shift.endsAt(),2);
        campaigns.edit(admin,campaign.id(),"Alimentos 2030","Novo propósito");
        assertThat(store.all(Notification.class)).hasSize(2).allMatch(n->n.volunteerId()==vol.id());
        assertThat(inbox.read(vol,store.all(Notification.class).getFirst().id()).seen()).isTrue();
    }
    @Test void cannotReduceCapacityBelowOccupancy() {
        agenda.edit(admin,shift.id(),shift.title(),shift.startsAt(),shift.endsAt(),2);agenda.enroll(vol,shift.id());people.approve(admin,other.id());agenda.enroll(other,shift.id());
        assertThatThrownBy(()->agenda.edit(admin,shift.id(),"Menor",shift.startsAt(),shift.endsAt(),1)).hasMessageContaining("Capacidade menor");
    }
    @Test void cancelledShiftReleasesRegistrationsAndNotifies() {
        agenda.enroll(vol,shift.id());agenda.finish(admin,shift.id(),true);
        assertThat(store.all(Registration.class).getFirst().status()).isEqualTo("CANCELADA");
        assertThat(store.all(Notification.class)).hasSize(1);
        assertThat(campaigns.close(admin,campaign.id()).status()).isEqualTo("ENCERRADA");
    }
    @Test void campaignCannotCloseWithOpenShifts() { assertThatThrownBy(()->campaigns.close(admin,campaign.id())).hasMessageContaining("turnos abertos"); }
    @Test void cannotFinishFutureShift() { assertThatThrownBy(()->agenda.finish(admin,shift.id(),false)).hasMessageContaining("Aguarde"); }
    @Test void attendanceHoursFeedbackAndBadge() {
        var r=agenda.enroll(vol,shift.id());
        store.save(new Shift(shift.id(),campaign.id(),"Passado",LocalDateTime.of(2029,12,30,8,0),LocalDateTime.of(2029,12,30,11,30),1,"ABERTO"));
        agenda.finish(admin,shift.id(),false);assertThat(agenda.attendance(admin,r.id(),true).hours()).isEqualTo(3.5);
        var feedback=reviews.submit(vol,r.id(),5,"Excelente organização");
        assertThat(reviews.submit(vol,r.id(),4,"Atualizando avaliação").id()).isEqualTo(feedback.id());
        assertThatThrownBy(()->agenda.attendance(admin,r.id(),true)).isInstanceOf(Rule.class);
        assertThat(reporting.save(admin,"Balanço").content()).contains("Horas voluntárias: 3.5");
    }
    @Test void attendanceRequiresAnExplicitChoice() throws Exception {
        Registration registration = agenda.enroll(vol, shift.id());
        var start = LocalDateTime.of(2029, 12, 30, 8, 0);
        store.save(new Shift(shift.id(), campaign.id(), "Turno concluído", start, start.plusHours(2), 1, "CONCLUIDO"));
        String endpoint = "/api/registrations/" + registration.id() + "/attendance";

        mvc.perform(post(endpoint).with(user(admin.email())).with(csrf())
                        .contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Informe se o voluntário esteve presente ou ausente."));
        mvc.perform(post(endpoint).with(user(admin.email())).with(csrf())
                        .contentType("application/json").content("{\"attended\":null}"))
                .andExpect(status().isBadRequest());
        assertThat(store.get(Registration.class, registration.id()).status()).isEqualTo("INSCRITO");

        mvc.perform(post(endpoint).with(user(admin.email())).with(csrf())
                        .contentType("application/json").content("{\"attended\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AUSENTE"));
    }
    @Test void feedbackRequiresConfirmedPresenceAndValidRating() {
        var r=agenda.enroll(vol,shift.id());assertThatThrownBy(()->reviews.submit(vol,r.id(),5,"Bom")).hasMessageContaining("presença");
        store.save(new Registration(r.id(),shift.id(),vol.id(),"PRESENTE",2));
        assertThatThrownBy(()->reviews.submit(vol,r.id(),6,"Bom")).hasMessageContaining("Nota");
    }
    @Test void registrationAndNoticeOwnershipIsEnforced() {
        var r=agenda.enroll(vol,shift.id());assertThatThrownBy(()->agenda.cancelRegistration(other,r.id())).isInstanceOf(Rule.class).hasMessageContaining("autorizado");
        campaigns.edit(admin,campaign.id(),"Mudança","Nova descrição");
        assertThatThrownBy(()->inbox.read(other,store.all(Notification.class).getFirst().id())).hasMessageContaining("autorizado");
    }
    @Test void volunteerCanDeliverOnlyForOwnCampaign() {
        inventory.move(admin,campaign.id(),item.id(),10,"DOACAO","Teste");
        assertThatThrownBy(()->distribution.deliver(vol,campaign.id(),item.id(),1,"F1",2,2,"VULNERABILIDADE")).hasMessageContaining("participar");
        agenda.enroll(vol,shift.id());assertThat(distribution.deliver(vol,campaign.id(),item.id(),1,"F1",2,2,"VULNERABILIDADE").status()).isEqualTo("ENTREGUE");
    }
    @Test void reportsSeparateUnitsAndPreserveSnapshotsAfterReversalAndAdjustment() {
        var beans=inventory.create(admin,"Feijão","kg");
        var kit=inventory.create(admin,"Higiene","kit");
        var grams=inventory.create(admin,"Tempero","g");
        inventory.move(admin,campaign.id(),item.id(),120,"DOACAO","Arroz");
        inventory.move(admin,campaign.id(),beans.id(),100,"DOACAO","Feijão");
        inventory.move(admin,campaign.id(),kit.id(),2,"DOACAO","Kits");
        inventory.move(admin,campaign.id(),grams.id(),500,"DOACAO","Tempero");
        inventory.move(admin,campaign.id(),item.id(),-5,"AJUSTE","Contagem física");
        distribution.deliver(admin,campaign.id(),beans.id(),10,"F1",2,2,"VULNERABILIDADE");
        var reversed=distribution.deliver(admin,campaign.id(),kit.id(),1,"F2",2,2,"VULNERABILIDADE");
        distribution.reverse(admin,reversed.id(),"Devolução");
        var saved=reporting.save(admin,"Unidades distintas");
        assertThat(saved.content()).isEqualTo("Doações recebidas: 500 g; 220 kg; 2 kit\nEstoque atual: 500 g; 205 kg; 2 kit\nItens entregues: 0 g; 10 kg; 0 kit\nHoras voluntárias: 0.0");
        inventory.move(admin,campaign.id(),kit.id(),3,"DOACAO","Nova doação");
        assertThat(store.get(Report.class,saved.id()).content()).isEqualTo(saved.content());
        assertThat(reporting.save(admin,"Novo retrato").content()).contains("Estoque atual: 500 g; 205 kg; 5 kit");
    }
    @Test void reportsHandleZeroStockAndEmptyCatalog() {
        assertThat(reporting.save(admin,"Sem movimentos").content()).isEqualTo("Doações recebidas: 0 kg\nEstoque atual: 0 kg\nItens entregues: 0 kg\nHoras voluntárias: 0.0");
        for(var need:store.all(Need.class)) store.delete(Need.class,need.id());
        store.delete(Item.class,item.id());
        assertThat(reporting.save(admin,"Sem catálogo").content()).isEqualTo("Doações recebidas: Nenhum item cadastrado\nEstoque atual: Nenhum item cadastrado\nItens entregues: Nenhum item cadastrado\nHoras voluntárias: 0.0");
    }
    @Test void reportTotalsUseLongAcrossItemsWithTheSameUnit() {
        var beans=inventory.create(admin,"Feijão","kg");
        inventory.move(admin,campaign.id(),item.id(),Integer.MAX_VALUE,"DOACAO","Arroz");
        inventory.move(admin,campaign.id(),beans.id(),Integer.MAX_VALUE,"DOACAO","Feijão");
        assertThat(reporting.save(admin,"Total grande").content()).contains("Doações recebidas: 4294967294 kg\nEstoque atual: 4294967294 kg");
    }
    @Test void reportAccessAndDeletion() {
        assertThatThrownBy(()->reporting.save(vol,"Proibido")).hasMessageContaining("restrito");
        var r=reporting.save(admin,"Mensal"); reporting.delete(admin,r.id()); assertThat(store.all(Report.class)).isEmpty();
    }
    @Test void stateNeverLeaksPasswordHashOrOtherPeopleToVolunteer() throws Exception {
        mvc.perform(get("/api/state").with(user(vol.email()).roles("VOLUNTEER"))).andExpect(status().isOk())
            .andExpect(jsonPath("$.volunteers.length()").value(1)).andExpect(jsonPath("$.me.passwordHash").doesNotExist())
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("$2a$"))));
    }
    @Test void anonymousIsUnauthorizedAndMutationsRequireCsrf() throws Exception {
        mvc.perform(get("/api/state")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/campaigns").with(user(admin.email())).contentType("application/json").content("{\"name\":\"X\",\"description\":\"Y\"}")).andExpect(status().isForbidden());
    }
    @Test void volunteerCannotCreateCampaignOverHttp() throws Exception {
        mvc.perform(post("/api/campaigns").with(user(vol.email())).with(csrf()).contentType("application/json").content("{\"name\":\"X\",\"description\":\"Y\"}")).andExpect(status().isForbidden());
    }
    @Test void signupValidatesEmailAndPasswordsAndStoresHash() throws Exception {
        mvc.perform(post("/api/register").with(csrf()).contentType("application/json").content("{\"name\":\"João\",\"email\":\"invalid\",\"password\":\"short\"}")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/register").with(csrf()).contentType("application/json").content("{\"name\":\"João\",\"email\":\"joao@test.local\",\"password\":\"SenhaSegura123!\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.approved").value(false)).andExpect(jsonPath("$.role").value("VOLUNTEER"));
        var v=store.all(Volunteer.class).stream().filter(u->u.email().equals("joao@test.local")).findFirst().orElseThrow();
        assertThat(passwords.matches("SenhaSegura123!",v.passwordHash())).isTrue();
    }
    @Test void signupValidatesTheEncodedSizeOfUnicodePasswords() throws Exception {
        String admissible = "á".repeat(36);
        String tooLong = admissible + "á";
        String signup = "{\"name\":\"João\",\"email\":\"joao@test.local\",\"password\":\"%s\"}";

        mvc.perform(post("/api/register").with(csrf()).contentType("application/json")
                        .content(signup.formatted(admissible)))
                .andExpect(status().isOk());
        mvc.perform(post("/api/register").with(csrf()).contentType("application/json")
                        .content(signup.formatted(tooLong).replace("joao@test.local", "outro@test.local")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("A senha deve ocupar até 72 bytes em UTF-8."));

        mvc.perform(post("/api/login").with(csrf()).param("email", "joao@test.local").param("password", admissible))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/login").with(csrf()).param("email", "joao@test.local").param("password", tooLong))
                .andExpect(status().isUnauthorized());
    }
    @Test void loginRejectsWrongPasswordAndAcceptsCorrectPassword() throws Exception {
        mvc.perform(post("/api/login").with(csrf()).param("email",vol.email()).param("password","wrong")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/login").with(csrf()).param("email",vol.email()).param("password","Voluntario123!")).andExpect(status().isNoContent());
    }
    @Test void invalidDeliveryHttpRollsBackStock() throws Exception {
        inventory.move(admin,campaign.id(),item.id(),10,"DOACAO","Teste");
        mvc.perform(post("/api/deliveries").with(user(admin.email())).with(csrf()).contentType("application/json")
            .content("{\"campaignId\":"+campaign.id()+",\"itemId\":"+item.id()+",\"quantity\":2,\"beneficiary\":\"F1\",\"vulnerability\":3,\"members\":1,\"strategy\":\"INVALIDA\"}"))
            .andExpect(status().isUnprocessableEntity());
        assertThat(store.get(Item.class,item.id()).balance()).isEqualTo(10);
    }
}
