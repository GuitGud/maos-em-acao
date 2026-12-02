package br.org.maosemacao.domain.voluntariado.agenda;

import java.util.List;

public interface ShiftRepository {
    Shift getShift(long id);
    Shift lockShift(long id);
    List<Shift> shifts();
    Shift saveShift(Shift shift);

    Registration getRegistration(long id);
    Registration lockRegistration(long id);
    List<Registration> registrations();
    Registration saveRegistration(Registration registration);
}
