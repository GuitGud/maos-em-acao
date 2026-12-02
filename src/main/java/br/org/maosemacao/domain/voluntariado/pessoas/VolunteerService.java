package br.org.maosemacao.domain.voluntariado.pessoas;

import br.org.maosemacao.domain.Rule;
import br.org.maosemacao.domain.event.Events;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public class VolunteerService {
    private final VolunteerRepository volunteers;
    private final Events events;

    public VolunteerService(VolunteerRepository volunteers, Events events) {
        this.volunteers = volunteers;
        this.events = events;
    }

    public Volunteer register(String name, String email, Supplier<String> passwordHash) {
        String normalized = email.strip().toLowerCase(Locale.ROOT);
        Rule.require(volunteers.volunteers().stream().noneMatch(v -> v.email().equals(normalized)), "E-mail já cadastrado");
        return volunteers.saveVolunteer(new Volunteer(null, name.strip(), normalized, passwordHash.get(), false, "VOLUNTEER"));
    }

    public Volunteer approve(Volunteer actor, long id) {
        actor.requireAdmin();
        Volunteer volunteer = volunteers.lockVolunteer(id);
        Rule.require(!volunteer.approved(), "Voluntário já aprovado");
        Volunteer saved = volunteers.saveVolunteer(new Volunteer(volunteer.id(), volunteer.name(), volunteer.email(),
                volunteer.passwordHash(), true, volunteer.role()));
        events.publish(new Events.Change(List.of(id), "Seu cadastro foi aprovado. Você já pode participar dos turnos."));
        return saved;
    }

    public Volunteer updateProfile(Volunteer actor, String name) {
        Volunteer volunteer = volunteers.lockVolunteer(actor.id());
        return volunteers.saveVolunteer(new Volunteer(volunteer.id(), Rule.text(name, 100), volunteer.email(),
                volunteer.passwordHash(), volunteer.approved(), volunteer.role()));
    }
}
