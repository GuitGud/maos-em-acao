package br.org.maosemacao.bdd;

import br.org.maosemacao.domain.voluntariado.avaliacoes.Feedback;
import br.org.maosemacao.domain.voluntariado.avaliacoes.FeedbackService;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import static org.assertj.core.api.Assertions.assertThat;

public class FeedbackSteps {
    private final Steps data;
    private final FeedbackService feedback;
    private Long originalId;

    public FeedbackSteps(Steps data, FeedbackService feedback) {
        this.data = data;
        this.feedback = feedback;
    }

    @Quando("{ator} avalia a ação com nota {int} e comentário {texto}")
    public void submit(Volunteer actor, int rating, String comment) {
        data.attempt(() -> {
            var saved = feedback.submit(actor, data.registration.id(), rating, comment);
            if (originalId == null) originalId = saved.id();
        });
    }

    @Entao("a inscrição tem uma única avaliação com nota {int} e comentário {string}")
    public void evaluation(int rating, String comment) {
        assertThat(data.store.all(Feedback.class)).filteredOn(f -> f.registrationId() == data.registration.id())
                .singleElement().satisfies(f -> {
                    assertThat(f.id()).isEqualTo(originalId);
                    assertThat(f.rating()).isEqualTo(rating);
                    assertThat(f.comment()).isEqualTo(comment);
                });
    }
}
