package br.org.maosemacao.domain.voluntariado.avaliacoes;

import java.util.List;

public interface FeedbackRepository {
    List<Feedback> feedback();
    Feedback saveFeedback(Feedback feedback);
}
