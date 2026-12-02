package br.org.maosemacao.domain.comunicacao.caixaentrada;

import java.time.LocalDateTime;

public record Notification(Long id, long volunteerId, String message, boolean seen, LocalDateTime createdAt) {

}
