package br.org.maosemacao.bdd;

import br.org.maosemacao.domain.voluntariado.agenda.Registration;
import br.org.maosemacao.domain.voluntariado.agenda.Shift;
import br.org.maosemacao.domain.voluntariado.agenda.ShiftService;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.nio.charset.StandardCharsets;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class AgendaSteps {
    private final Steps data;
    private final ShiftService agenda;
    private final MockMvc mvc;
    private Shift anotherShift;
    private Long originalRegistrationId;
    private MvcResult attendanceResponse;

    public AgendaSteps(Steps data, ShiftService agenda, MockMvc mvc) {
        this.data = data;
        this.agenda = agenda;
        this.mvc = mvc;
    }

    @Dado("um turno futuro com {int} vaga(s)")
    public void futureShift(int capacity) {
        var start = data.time.now().plusDays(1);
        data.shift = agenda.create(data.admin, data.campaign.id(), "Coleta", start, start.plusHours(4), capacity);
    }

    @Dado("outro turno que começa {int} minutos após o primeiro")
    public void anotherShift(int offset) {
        var start = data.shift.startsAt().plusMinutes(offset);
        anotherShift = agenda.create(data.admin, data.campaign.id(), "Triagem", start, start.plusHours(4), 2);
    }

    @Dado("que {ator} já se inscreveu no turno")
    public void enrolled(Volunteer actor) {
        enroll(actor, data.shift.id());
    }

    @Dado("que o voluntário já se inscreveu no outro turno")
    public void enrolledInOtherShift() {
        agenda.enroll(data.volunteer, anotherShift.id());
    }

    @Dado("que o turno já começou")
    public void shiftStarted() {
        data.time.advanceTo(data.shift.startsAt());
    }

    @Dado("que o turno já terminou")
    public void shiftEnded() {
        data.time.advanceTo(data.shift.endsAt());
    }

    @Dado("que a presença do voluntário foi confirmada")
    public void present() {
        enroll(data.volunteer, data.shift.id());
        shiftEnded();
        data.shift = agenda.finish(data.admin, data.shift.id(), false);
        data.registration = agenda.attendance(data.admin, data.registration.id(), true);
    }

    @Quando("{ator} cria um turno daqui a {int} minutos, de {int} minutos, com {int} vaga(s)")
    public void create(Volunteer actor, int offset, int duration, int capacity) {
        var start = data.time.now().plusMinutes(offset);
        data.attempt(() -> data.shift = agenda.create(actor, data.campaign.id(), "Coleta", start, start.plusMinutes(duration), capacity));
    }

    @Quando("a gestão cria um turno sem {word}")
    public void createWithoutDate(String missingDate) {
        var start = data.time.now().plusDays(1);
        data.attempt(() -> agenda.create(data.admin, data.campaign.id(), "Coleta",
                missingDate.equals("início") ? null : start, missingDate.equals("término") ? null : start.plusHours(4), 2));
    }

    @Quando("{ator} altera o título do turno para {texto}")
    public void edit(Volunteer actor, String title) {
        data.attempt(() -> data.shift = agenda.edit(actor, data.shift.id(), title,
                data.shift.startsAt(), data.shift.endsAt(), data.shift.capacity()));
    }

    @Quando("{ator} altera a capacidade do turno para {int} vaga(s)")
    public void capacity(Volunteer actor, int capacity) {
        data.attempt(() -> data.shift = agenda.edit(actor, data.shift.id(), data.shift.title(),
                data.shift.startsAt(), data.shift.endsAt(), capacity));
    }

    @Quando("{ator} desloca o turno original em {int} minutos")
    public void changeTime(Volunteer actor, int offset) {
        data.attempt(() -> data.shift = agenda.edit(actor, data.shift.id(), data.shift.title(),
                data.shift.startsAt().plusMinutes(offset), data.shift.endsAt().plusMinutes(offset), data.shift.capacity()));
    }

    @Quando("{ator} cancela o turno")
    public void cancelShift(Volunteer actor) {
        data.attempt(() -> data.shift = agenda.finish(actor, data.shift.id(), true));
    }

    @Quando("{ator} conclui o turno")
    public void finish(Volunteer actor) {
        data.attempt(() -> data.shift = agenda.finish(actor, data.shift.id(), false));
    }

    @Quando("{ator} se inscreve no turno")
    public void enroll(Volunteer actor) {
        data.attempt(() -> enroll(actor, data.shift.id()));
    }

    private void enroll(Volunteer actor, long shiftId) {
        var registered = agenda.enroll(actor, shiftId);
        if (actor.id().equals(data.volunteer.id())) {
            data.registration = registered;
            if (originalRegistrationId == null) originalRegistrationId = registered.id();
        }
    }

    @Quando("{ator} se inscreve no outro turno")
    public void enrollElsewhere(Volunteer actor) {
        data.attempt(() -> agenda.enroll(actor, anotherShift.id()));
    }

    @Quando("{ator} cancela a inscrição")
    public void cancelEnrollment(Volunteer actor) {
        data.attempt(() -> data.registration = agenda.cancelRegistration(actor, data.registration.id()));
    }

    @Quando("{ator} marca presença")
    public void markPresent(Volunteer actor) {
        data.attempt(() -> data.registration = agenda.attendance(actor, data.registration.id(), true));
    }

    @Quando("{ator} marca ausência")
    public void markAbsent(Volunteer actor) {
        data.attempt(() -> data.registration = agenda.attendance(actor, data.registration.id(), false));
    }

    @Quando("a gestão envia a presença {string} pela API")
    public void attendanceBody(String body) throws Exception {
        attendanceResponse = mvc.perform(post("/api/registrations/{id}/attendance", data.registration.id())
                .with(user(data.admin.email())).with(csrf()).contentType("application/json").content(body)).andReturn();
    }

    @Entao("a API exige escolher presença ou ausência")
    public void explicitAttendance() throws Exception {
        var response = attendanceResponse.getResponse();
        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(response.getContentAsString(StandardCharsets.UTF_8)).contains("presente ou ausente");
    }

    @Entao("o turno fica {string} com {int} vaga(s)")
    public void shiftState(String status, int capacity) {
        var saved = data.store.get(Shift.class, data.shift.id());
        assertThat(saved.status()).isEqualTo(status);
        assertThat(saved.capacity()).isEqualTo(capacity);
    }

    @Entao("há {int} inscrição/inscrições ativa/ativas")
    public void count(int expected) {
        assertThat(data.store.all(Registration.class)).filteredOn(r -> r.status().equals("INSCRITO")).hasSize(expected);
    }

    @Entao("a inscrição fica {string} com {double} horas")
    public void enrollmentState(String status, double hours) {
        var saved = data.store.get(Registration.class, data.registration.id());
        assertThat(saved.status()).isEqualTo(status);
        assertThat(saved.hours()).isEqualTo(hours);
    }

    @Entao("a reinscrição reutiliza o registro original")
    public void reusedRegistration() {
        assertThat(data.store.all(Registration.class)).filteredOn(r -> r.shiftId() == data.shift.id()
                && r.volunteerId() == data.volunteer.id()).singleElement().extracting(Registration::id)
                .isEqualTo(originalRegistrationId);
    }
}
