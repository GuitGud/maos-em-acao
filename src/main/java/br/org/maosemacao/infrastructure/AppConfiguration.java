package br.org.maosemacao.infrastructure;

import br.org.maosemacao.domain.campanhas.gestaocampanha.CampaignRepository;
import br.org.maosemacao.domain.campanhas.gestaocampanha.CampaignService;
import br.org.maosemacao.domain.comunicacao.caixaentrada.NotificationRepository;
import br.org.maosemacao.domain.comunicacao.caixaentrada.NotificationService;
import br.org.maosemacao.domain.distribuicao.entregas.DeliveryRepository;
import br.org.maosemacao.domain.distribuicao.entregas.DeliveryService;
import br.org.maosemacao.domain.distribuicao.prestacaocontas.ReportRepository;
import br.org.maosemacao.domain.distribuicao.prestacaocontas.ReportService;
import br.org.maosemacao.domain.distribuicao.prestacaocontas.Reports;
import br.org.maosemacao.domain.estoque.inventario.ItemRepository;
import br.org.maosemacao.domain.estoque.inventario.ItemService;
import br.org.maosemacao.domain.event.Events;
import br.org.maosemacao.domain.voluntariado.agenda.ShiftRepository;
import br.org.maosemacao.domain.voluntariado.agenda.ShiftService;
import br.org.maosemacao.domain.voluntariado.avaliacoes.FeedbackRepository;
import br.org.maosemacao.domain.voluntariado.avaliacoes.FeedbackService;
import br.org.maosemacao.domain.voluntariado.pessoas.VolunteerRepository;
import br.org.maosemacao.domain.voluntariado.pessoas.VolunteerService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Clock;

@Configuration
public class AppConfiguration {
    @Bean Clock clock() { return Clock.systemUTC(); }

    @Bean NotificationService notificationService(NotificationRepository repository, Clock clock) {
        return new NotificationService(repository, clock);
    }

    @Bean Events events(NotificationService notifications) {
        return new Events(notifications);
    }

    @Bean CampaignService campaignService(CampaignRepository campaigns, ItemRepository items,
                                          ShiftRepository shifts, Events events) {
        return new CampaignService(campaigns, items, shifts, events);
    }

    @Bean ItemService itemService(ItemRepository items, CampaignRepository campaigns, Clock clock) {
        return new ItemService(items, campaigns, clock);
    }

    @Bean VolunteerService volunteerService(VolunteerRepository volunteers, Events events) {
        return new VolunteerService(volunteers, events);
    }

    @Bean ShiftService shiftService(ShiftRepository shifts, CampaignRepository campaigns,
                                    VolunteerRepository volunteers, Events events, Clock clock) {
        return new ShiftService(shifts, campaigns, volunteers, events, clock);
    }

    @Bean FeedbackService feedbackService(FeedbackRepository feedback, ShiftRepository shifts) {
        return new FeedbackService(feedback, shifts);
    }

    @Bean DeliveryService deliveryService(DeliveryRepository deliveries, CampaignRepository campaigns,
                                          ItemRepository items, ShiftRepository shifts, Clock clock) {
        return new DeliveryService(deliveries, campaigns, items, shifts, clock);
    }

    @Bean ReportService reportService(ReportRepository reports, ItemRepository inventory,
                                       DeliveryRepository deliveries, ShiftRepository shifts, Clock clock) {
        var generator = new Reports.AccessProxy(new Reports.Summary(inventory, deliveries, shifts));
        return new ReportService(reports, generator, clock);
    }
}
