package br.com.nassau.tickets.web.dto;

import br.com.nassau.tickets.domain.StatusSenha;
import br.com.nassau.tickets.domain.TipoSenha;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Estruturas dos relatórios diário e mensal. */
public final class RelatorioDtos {

    private RelatorioDtos() { }

    public record Relatorio(
            String tipoRelatorio,
            LocalDate inicio,
            LocalDate fim,
            LocalDateTime geradoEm,
            Resumo resumo,
            List<DesempenhoAtendente> desempenhoPorAtendente,
            List<LinhaDetalhada> detalhado,
            List<LinhaAuditoria> auditoria) { }

    public record Resumo(
            long totalEmitidas,
            long totalAtendidas,
            long totalNaoCompareceram,
            long totalDescartadas,
            Map<TipoSenha, Long> emitidasPorTipo,
            Map<TipoSenha, Long> atendidasPorTipo,
            Double tempoMedioAtendimentoMinutos,
            Map<TipoSenha, Double> tempoMedioAtendimentoPorTipoMinutos,
            Double tempoMedioEsperaMinutos,
            Double percentualNaoAtendidas) { }

    public record DesempenhoAtendente(String atendente, long atendimentos, Double tempoMedioAtendimentoMinutos) { }

    /** Para senhas não atendidas, dataHoraAtendimento e guiche ficam em branco (null). */
    public record LinhaDetalhada(
            String numero,
            TipoSenha tipo,
            StatusSenha status,
            LocalDateTime dataHoraEmissao,
            LocalDateTime dataHoraAtendimento,
            Integer guiche) { }

    public record LinhaAuditoria(
            String atendente,
            Integer guiche,
            String senha,
            StatusSenha status,
            LocalDateTime primeiraChamada,
            LocalDateTime segundaChamada,
            LocalDateTime inicioAtendimento,
            LocalDateTime fimAtendimento) { }
}
