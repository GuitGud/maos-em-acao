package br.org.maosemacao.domain.comunicacao.caixaentrada;

import br.org.maosemacao.domain.event.Events;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import java.time.Clock;
import java.time.LocalDateTime;

public class NotificationService implements Events.Observer {
    private final NotificationRepository notifications;
    private final Clock clock;

    public NotificationService(NotificationRepository notifications, Clock clock) {
        this.notifications = notifications;
        this.clock = clock;
    }

    @Override
    public void on(Events.Change change) {
        change.recipients().stream().distinct().forEach(id ->
                notifications.saveNotification(new Notification(null, id, change.message(), false, LocalDateTime.now(clock))));
    }

    public Notification read(Volunteer actor, long id) {
        Notification notification = notifications.lockNotification(id);
        actor.requireOwner(notification.volunteerId());
        return notifications.saveNotification(new Notification(id, notification.volunteerId(),
                notification.message(), true, notification.createdAt()));
    }
}
