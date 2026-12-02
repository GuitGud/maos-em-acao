package br.org.maosemacao.domain.voluntariado.avaliacoes;

import br.org.maosemacao.domain.Rule;
import br.org.maosemacao.domain.voluntariado.agenda.Registration;
import br.org.maosemacao.domain.voluntariado.agenda.ShiftRepository;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;

public class FeedbackService {
    private final FeedbackRepository feedback;
    private final ShiftRepository shifts;

    public FeedbackService(FeedbackRepository feedback, ShiftRepository shifts) {
        this.feedback = feedback;
        this.shifts = shifts;
    }

    public Feedback submit(Volunteer actor, long registrationId, int rating, String comment) {
        Registration registration = shifts.lockRegistration(registrationId);
        actor.requireOwner(registration.volunteerId());
        Rule.require(registration.status().equals("PRESENTE"), "Feedback exige presença confirmada");
        Rule.require(rating >= 1 && rating <= 5, "Nota deve estar entre 1 e 5");
        Feedback previous = feedback.feedback().stream().filter(f -> f.registrationId() == registrationId).findFirst().orElse(null);
        return feedback.saveFeedback(new Feedback(previous == null ? null : previous.id(), registrationId,
                rating, Rule.text(comment, 1000)));
    }
}
