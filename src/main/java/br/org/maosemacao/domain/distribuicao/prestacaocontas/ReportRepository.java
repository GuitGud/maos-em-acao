package br.org.maosemacao.domain.distribuicao.prestacaocontas;

public interface ReportRepository {
    Report getReport(long id);
    Report saveReport(Report report);
    void deleteReport(long id);
}
