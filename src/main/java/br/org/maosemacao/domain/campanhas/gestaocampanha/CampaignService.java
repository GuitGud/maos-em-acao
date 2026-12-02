package br.org.maosemacao.domain.campanhas.gestaocampanha;

import br.org.maosemacao.domain.Rule;
import br.org.maosemacao.domain.estoque.inventario.ItemRepository;
import br.org.maosemacao.domain.event.Events;
import br.org.maosemacao.domain.voluntariado.agenda.Registration;
import br.org.maosemacao.domain.voluntariado.agenda.Shift;
import br.org.maosemacao.domain.voluntariado.agenda.ShiftRepository;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import java.util.Set;
import java.util.stream.Collectors;

public class CampaignService {
    private final CampaignRepository campaigns;
    private final ItemRepository items;
    private final ShiftRepository shifts;
    private final Events events;

    public CampaignService(CampaignRepository campaigns, ItemRepository items, ShiftRepository shifts, Events events) {
        this.campaigns = campaigns;
        this.items = items;
        this.shifts = shifts;
        this.events = events;
    }

    public Campaign create(Volunteer actor, String name, String description) {
        actor.requireAdmin();
        return campaigns.saveCampaign(new Campaign(null, Rule.text(name, 120), Rule.text(description, 2000), "RASCUNHO"));
    }

    public Campaign edit(Volunteer actor, long id, String name, String description) {
        actor.requireAdmin();
        Campaign updated = campaigns.saveCampaign(campaigns.lockCampaign(id).edit(name, description));
        notifyParticipants(id, "Campanha atualizada: " + updated.name());
        return updated;
    }

    public Campaign publish(Volunteer actor, long id) {
        actor.requireAdmin();
        Campaign campaign = campaigns.lockCampaign(id);
        return campaigns.saveCampaign(campaign.publish(campaigns.needs().stream().anyMatch(n -> n.campaignId() == id)));
    }

    public Campaign close(Volunteer actor, long id) {
        actor.requireAdmin();
        Campaign campaign = campaigns.lockCampaign(id);
        boolean hasOpenShifts = shifts.shifts().stream()
                .anyMatch(s -> s.campaignId() == id && s.status().equals("ABERTO"));
        Campaign closed = campaigns.saveCampaign(campaign.close(hasOpenShifts));
        notifyParticipants(id, "Campanha encerrada: " + campaign.name());
        return closed;
    }

    public Need setNeed(Volunteer actor, long campaignId, long itemId, int target) {
        actor.requireAdmin();
        Campaign campaign = campaigns.lockCampaign(campaignId);
        Rule.require(!campaign.status().equals("ENCERRADA"), "Campanha encerrada");
        items.getItem(itemId);
        Rule.require(target > 0, "Meta deve ser positiva");
        Need previous = campaigns.needs().stream()
                .filter(n -> n.campaignId() == campaignId && n.itemId() == itemId).findFirst().orElse(null);
        Need saved = campaigns.saveNeed(new Need(previous == null ? null : previous.id(), campaignId, itemId, target));
        notifyParticipants(campaignId, "Necessidades atualizadas: " + campaign.name());
        return saved;
    }

    private void notifyParticipants(long campaignId, String message) {
        Set<Long> shiftIds = shifts.shifts().stream().filter(s -> s.campaignId() == campaignId)
                .map(Shift::id).collect(Collectors.toSet());
        events.publish(new Events.Change(shifts.registrations().stream()
                .filter(r -> shiftIds.contains(r.shiftId())).map(Registration::volunteerId).toList(), message));
    }
}
