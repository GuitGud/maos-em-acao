package br.org.maosemacao.domain.voluntariado.avaliacoes;

public record Feedback(Long id, long registrationId, int rating, String comment) {

}
