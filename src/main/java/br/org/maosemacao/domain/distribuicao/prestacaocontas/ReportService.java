package br.org.maosemacao.domain.distribuicao.prestacaocontas;

import br.org.maosemacao.domain.Rule;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import java.time.Clock;
import java.time.LocalDateTime;

public class ReportService {
    private final ReportRepository reports;
    private final Reports generator;
    private final Clock clock;

    public ReportService(ReportRepository reports, Reports generator, Clock clock) {
        this.reports = reports;
        this.generator = generator;
        this.clock = clock;
    }

    public Report save(Volunteer actor, String title) {
        String content = generator.generate(actor);
        return reports.saveReport(new Report(null, Rule.text(title, 120), content, LocalDateTime.now(clock), actor.id()));
    }

    public void delete(Volunteer actor, long id) {
        actor.requireAdmin();
        reports.getReport(id);
        reports.deleteReport(id);
    }
}
