package br.org.maosemacao.domain.distribuicao.prestacaocontas;

import java.time.LocalDateTime;

public record Report(Long id, String title, String content, LocalDateTime createdAt, long actorId) {

}
