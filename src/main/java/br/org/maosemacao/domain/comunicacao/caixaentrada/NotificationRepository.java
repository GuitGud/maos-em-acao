package br.org.maosemacao.domain.comunicacao.caixaentrada;

public interface NotificationRepository {
    Notification lockNotification(long id);
    Notification saveNotification(Notification notification);
}
