package br.org.maosemacao.domain.voluntariado.pessoas;

import java.util.List;

public interface VolunteerRepository {
    Volunteer lockVolunteer(long id);
    List<Volunteer> volunteers();
    Volunteer saveVolunteer(Volunteer volunteer);
}
