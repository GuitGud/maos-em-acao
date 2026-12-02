package br.org.maosemacao.domain.voluntariado.agenda;

import br.org.maosemacao.domain.Rule;
import br.org.maosemacao.domain.campanhas.gestaocampanha.CampaignRepository;
import br.org.maosemacao.domain.event.Events;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import br.org.maosemacao.domain.voluntariado.pessoas.VolunteerRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public class ShiftService {
    private final ShiftRepository shifts;
    private final CampaignRepository campaigns;
    private final VolunteerRepository volunteers;
    private final Events events;
    private final Clock clock;

    public ShiftService(ShiftRepository shifts, CampaignRepository campaigns, VolunteerRepository volunteers,
                        Events events, Clock clock) {
        this.shifts = shifts;
        this.campaigns = campaigns;
        this.volunteers = volunteers;
        this.events = events;
        this.clock = clock;
    }

    public Shift create(Volunteer actor, long campaignId, String title, LocalDateTime start, LocalDateTime end, int capacity) {
        actor.requireAdmin();
        campaigns.lockCampaign(campaignId).requirePublished();
        Shift.validate(start, end, capacity, now());
        return shifts.saveShift(new Shift(null, campaignId, Rule.text(title, 120), start, end, capacity, "ABERTO"));
    }

    public Shift edit(Volunteer actor, long id, String title, LocalDateTime start, LocalDateTime end, int capacity) {
        actor.requireAdmin();
        Shift original = shifts.getShift(id);
        campaigns.lockCampaign(original.campaignId()).requirePublished();
        Shift shift = shifts.lockShift(id);
        Rule.require(shift.status().equals("ABERTO"), "Turno não está aberto");
        Shift.validate(start, end, capacity, now());
        List<Registration> active = activeRegistrations(id);
        Rule.require(capacity >= active.size(), "Capacidade menor que inscrições existentes");
        for (long volunteerId : active.stream().mapToLong(Registration::volunteerId).sorted().toArray()) {
            volunteers.lockVolunteer(volunteerId);
            checkConflict(volunteerId, id, start, end);
        }
        Shift updated = shifts.saveShift(new Shift(id, shift.campaignId(), Rule.text(title, 120), start, end, capacity, shift.status()));
        notifyParticipants(id, "Turno alterado: " + updated.title() + ". Confira as novas datas.");
        return updated;
    }

    public Shift finish(Volunteer actor, long id, boolean cancel) {
        actor.requireAdmin();
        Shift original = shifts.getShift(id);
        campaigns.lockCampaign(original.campaignId());
        Shift shift = shifts.lockShift(id);
        Rule.require(shift.status().equals("ABERTO"), "Turno já finalizado");
        Rule.require(cancel || !shift.endsAt().isAfter(now()), "Aguarde o término do turno para concluí-lo");
        if (cancel) {
            for (Registration registration : activeRegistrations(id)) {
                shifts.saveRegistration(new Registration(registration.id(), id, registration.volunteerId(), "CANCELADA", 0));
            }
        }
        notifyParticipants(id, cancel ? "Turno cancelado: " + shift.title() : "Turno concluído: " + shift.title());
        return shifts.saveShift(new Shift(id, shift.campaignId(), shift.title(), shift.startsAt(), shift.endsAt(),
                shift.capacity(), cancel ? "CANCELADO" : "CONCLUIDO"));
    }

    public Registration enroll(Volunteer actor, long shiftId) {
        Shift original = shifts.getShift(shiftId);
        campaigns.lockCampaign(original.campaignId()).requirePublished();
        Shift shift = shifts.lockShift(shiftId);
        Volunteer volunteer = volunteers.lockVolunteer(actor.id());
        Rule.require(volunteer.approved(), "Cadastro ainda não aprovado");
        shift.canEnroll(activeRegistrations(shiftId).size(), now());
        Registration previous = shifts.registrations().stream()
                .filter(r -> r.shiftId() == shiftId && r.volunteerId() == actor.id()).findFirst().orElse(null);
        Rule.require(previous == null || previous.status().equals("CANCELADA"), "Inscrição já existe");
        checkConflict(actor.id(), shiftId, shift.startsAt(), shift.endsAt());
        return shifts.saveRegistration(new Registration(previous == null ? null : previous.id(), shiftId, actor.id(), "INSCRITO", 0));
    }

    public Registration cancelRegistration(Volunteer actor, long id) {
        Registration original = shifts.getRegistration(id);
        Shift shift = shifts.lockShift(original.shiftId());
        Registration registration = shifts.getRegistration(id);
        actor.requireOwner(registration.volunteerId());
        Rule.require(registration.status().equals("INSCRITO") && shift.status().equals("ABERTO") && shift.startsAt().isAfter(now()),
                "Inscrição não pode mais ser cancelada");
        return shifts.saveRegistration(new Registration(id, registration.shiftId(), registration.volunteerId(), "CANCELADA", 0));
    }

    public Registration attendance(Volunteer actor, long id, boolean attended) {
        actor.requireAdmin();
        Registration original = shifts.getRegistration(id);
        Shift shift = shifts.lockShift(original.shiftId());
        Registration registration = shifts.lockRegistration(id);
        Rule.require(shift.status().equals("CONCLUIDO") && registration.status().equals("INSCRITO"),
                "Presença exige turno concluído e inscrição pendente");
        double hours = attended ? Duration.between(shift.startsAt(), shift.endsAt()).toMinutes() / 60.0 : 0;
        return shifts.saveRegistration(new Registration(id, registration.shiftId(), registration.volunteerId(),
                attended ? "PRESENTE" : "AUSENTE", hours));
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    private List<Registration> activeRegistrations(long id) {
        return shifts.registrations().stream().filter(r -> r.shiftId() == id && r.status().equals("INSCRITO")).toList();
    }

    private void checkConflict(long volunteerId, long except, LocalDateTime start, LocalDateTime end) {
        for (Registration registration : shifts.registrations()) {
            if (registration.volunteerId() == volunteerId && registration.shiftId() != except && registration.status().equals("INSCRITO")) {
                Shift other = shifts.getShift(registration.shiftId());
                Rule.require(!start.isBefore(other.endsAt()) || !end.isAfter(other.startsAt()), "Conflito com outro turno inscrito");
            }
        }
    }

    private void notifyParticipants(long id, String message) {
        var recipients = shifts.registrations().stream().filter(r -> r.shiftId() == id).map(Registration::volunteerId).toList();
        events.publish(new Events.Change(recipients, message));
    }
}
