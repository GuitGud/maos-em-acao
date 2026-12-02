package br.org.maosemacao.domain.voluntariado.agenda;

public record Registration(Long id, long shiftId, long volunteerId, String status, double hours) {

}
