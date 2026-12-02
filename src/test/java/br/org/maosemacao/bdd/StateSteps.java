package br.org.maosemacao.bdd;

import br.org.maosemacao.domain.campanhas.gestaocampanha.Campaign;
import br.org.maosemacao.domain.distribuicao.entregas.Delivery;
import br.org.maosemacao.domain.distribuicao.entregas.DeliveryService;
import br.org.maosemacao.domain.distribuicao.prestacaocontas.ReportService;
import br.org.maosemacao.domain.voluntariado.agenda.ShiftService;
import br.org.maosemacao.domain.voluntariado.avaliacoes.Feedback;
import br.org.maosemacao.domain.voluntariado.avaliacoes.FeedbackService;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import static org.hamcrest.Matchers.contains;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class StateSteps {
    private final Steps data;
    private final ShiftService agenda;
    private final FeedbackService feedback;
    private final DeliveryService deliveries;
    private final ReportService reports;
    private final MockMvc mvc;
    private ResultActions state;
    private Campaign draft;
    private Feedback ownFeedback;
    private Delivery ownDelivery;

    public StateSteps(Steps data, ShiftService agenda, FeedbackService feedback,
                      DeliveryService deliveries, ReportService reports, MockMvc mvc) {
        this.data = data;
        this.agenda = agenda;
        this.feedback = feedback;
        this.deliveries = deliveries;
        this.reports = reports;
        this.mvc = mvc;
    }

    @Dado("uma campanha em rascunho e registros privados de dois voluntários")
    public void dataForTwoPeople() {
        data.publishedWithStock(10);
        draft = data.campaigns.create(data.admin, "Rascunho privado", "Em planejamento");
        data.campaigns.setNeed(data.admin, draft.id(), data.item.id(), 15);

        var start = data.time.now().plusDays(1);
        data.shift = agenda.create(data.admin, data.campaign.id(), "Separação", start, start.plusHours(2), 2);
        data.registration = agenda.enroll(data.volunteer, data.shift.id());
        var otherRegistration = agenda.enroll(data.other, data.shift.id());

        data.time.advanceTo(data.shift.endsAt());
        agenda.finish(data.admin, data.shift.id(), false);
        agenda.attendance(data.admin, data.registration.id(), true);
        agenda.attendance(data.admin, otherRegistration.id(), true);
        ownFeedback = feedback.submit(data.volunteer, data.registration.id(), 5, "Minha avaliação");
        feedback.submit(data.other, otherRegistration.id(), 4, "Avaliação de outra pessoa");
        ownDelivery = deliveries.deliver(data.volunteer, data.campaign.id(), data.item.id(), 1, "F-1", 2, 4, "VULNERABILIDADE");
        deliveries.deliver(data.other, data.campaign.id(), data.item.id(), 1, "F-2", 2, 4, "VULNERABILIDADE");
        reports.save(data.admin, "Balanço reservado");
    }

    @Quando("o voluntário abre o painel")
    public void loadState() throws Exception {
        state = mvc.perform(get("/api/state").with(user(data.volunteer.email()))).andExpect(status().isOk());
    }

    @Entao("o painel mostra apenas dados próprios e campanhas visíveis ao voluntário")
    public void visibleRecords() throws Exception {
        state.andExpect(jsonPath("$.campaigns[*].id", contains(data.campaign.id().intValue())))
                .andExpect(jsonPath("$.needs[*].campaignId", contains(data.campaign.id().intValue())))
                .andExpect(jsonPath("$.campaigns[?(@.id == " + draft.id() + ")]").isEmpty())
                .andExpect(jsonPath("$.volunteers[*].email", contains(data.volunteer.email())))
                .andExpect(jsonPath("$.registrations[*].id", contains(data.registration.id().intValue())))
                .andExpect(jsonPath("$.feedback[*].id", contains(ownFeedback.id().intValue())))
                .andExpect(jsonPath("$.deliveries[*].id", contains(ownDelivery.id().intValue())))
                .andExpect(jsonPath("$.notifications[*].volunteerId", contains(data.volunteer.id().intValue())))
                .andExpect(jsonPath("$.movements").isEmpty())
                .andExpect(jsonPath("$.reports").isEmpty())
                .andExpect(jsonPath("$.me.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.volunteers[0].passwordHash").doesNotExist());
    }
}
