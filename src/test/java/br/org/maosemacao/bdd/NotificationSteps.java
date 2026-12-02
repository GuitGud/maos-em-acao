package br.org.maosemacao.bdd;

import br.org.maosemacao.domain.comunicacao.caixaentrada.Notification;
import br.org.maosemacao.domain.comunicacao.caixaentrada.NotificationService;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import static org.assertj.core.api.Assertions.assertThat;

public class NotificationSteps {
    private final Steps data;
    private final NotificationService inbox;

    public NotificationSteps(Steps data, NotificationService inbox) {
        this.data = data;
        this.inbox = inbox;
    }

    @Quando("{ator} marca o aviso como lido")
    public void read(Volunteer actor) {
        long id = data.store.all(Notification.class).stream()
                .filter(n -> n.volunteerId() == data.volunteer.id()).findFirst().orElseThrow().id();
        data.attempt(() -> inbox.read(actor, id));
    }

    @Entao("o voluntário recebe um único aviso não lido sobre {string}")
    public void notified(String message) {
        assertThat(data.store.all(Notification.class)).filteredOn(n -> n.message().contains(message))
                .singleElement().satisfies(n -> {
                    assertThat(n.volunteerId()).isEqualTo(data.volunteer.id());
                    assertThat(n.seen()).isFalse();
                });
    }

    @Entao("o aviso do voluntário está lido")
    public void seen() {
        assertThat(data.store.all(Notification.class)).filteredOn(n -> n.volunteerId() == data.volunteer.id())
                .singleElement().extracting(Notification::seen).isEqualTo(true);
    }
}
