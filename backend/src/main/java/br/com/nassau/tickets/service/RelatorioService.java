package br.com.nassau.tickets.service;

import br.com.nassau.tickets.domain.Senha;
import br.com.nassau.tickets.domain.StatusSenha;
import br.com.nassau.tickets.domain.TipoSenha;
import br.com.nassau.tickets.repository.SenhaRepository;
import br.com.nassau.tickets.web.dto.RelatorioDtos.DesempenhoAtendente;
import br.com.nassau.tickets.web.dto.RelatorioDtos.LinhaAuditoria;
import br.com.nassau.tickets.web.dto.RelatorioDtos.LinhaDetalhada;
import br.com.nassau.tickets.web.dto.RelatorioDtos.Relatorio;
import br.com.nassau.tickets.web.dto.RelatorioDtos.Resumo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Relatórios diário e mensal (perfil gestor). */
@Service
public class RelatorioService {

    private final SenhaRepository senhas;
    private final Clock clock;

    public RelatorioService(SenhaRepository senhas, Clock clock) {
        this.senhas = senhas;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Relatorio diario(LocalDate data) {
        LocalDate dia = data == null ? LocalDate.now(clock) : data;
        return gerar("DIARIO", dia, dia);
    }

    @Transactional(readOnly = true)
    public Relatorio mensal(YearMonth mes) {
        YearMonth m = mes == null ? YearMonth.now(clock) : mes;
        return gerar("MENSAL", m.atDay(1), m.atEndOfMonth());
    }

    private Relatorio gerar(String tipoRelatorio, LocalDate inicio, LocalDate fim) {
        List<Senha> lista = senhas.buscarPorPeriodo(inicio, fim);
        List<Senha> atendidas = lista.stream().filter(s -> s.getStatus() == StatusSenha.ATENDIDA).toList();

        Map<TipoSenha, Long> emitidasPorTipo = contarPorTipo(lista);
        Map<TipoSenha, Long> atendidasPorTipo = contarPorTipo(atendidas);
        Map<TipoSenha, Double> tempoPorTipo = new EnumMap<>(TipoSenha.class);
        for (TipoSenha t : TipoSenha.values()) {
            tempoPorTipo.put(t, mediaMinutos(atendidas.stream().filter(s -> s.getTipo() == t),
                    Senha::getInicioAtendimentoEm, Senha::getFimAtendimentoEm));
        }

        long naoCompareceram = contar(lista, s -> s.getStatus() == StatusSenha.NAO_COMPARECEU);
        long descartadas = contar(lista, s -> s.getStatus() == StatusSenha.DESCARTADA);
        Double percentualNaoAtendidas = lista.isEmpty() ? null
                : arredondar(100.0 * (naoCompareceram + descartadas) / lista.size());

        Resumo resumo = new Resumo(
                lista.size(), atendidas.size(), naoCompareceram, descartadas,
                emitidasPorTipo, atendidasPorTipo,
                mediaMinutos(atendidas.stream(), Senha::getInicioAtendimentoEm, Senha::getFimAtendimentoEm),
                tempoPorTipo,
                mediaMinutos(lista.stream().filter(s -> s.getPrimeiraChamadaEm() != null),
                        Senha::getEmitidaEm, Senha::getPrimeiraChamadaEm),
                percentualNaoAtendidas);

        List<DesempenhoAtendente> desempenho = atendidas.stream()
                .filter(s -> s.getAtendente() != null)
                .collect(Collectors.groupingBy(s -> s.getAtendente().getNome()))
                .entrySet().stream()
                .map(e -> new DesempenhoAtendente(e.getKey(), e.getValue().size(),
                        mediaMinutos(e.getValue().stream(), Senha::getInicioAtendimentoEm, Senha::getFimAtendimentoEm)))
                .sorted(Comparator.comparing(DesempenhoAtendente::atendente))
                .toList();

        List<LinhaDetalhada> detalhado = lista.stream().map(s -> {
            boolean foiAtendida = s.getInicioAtendimentoEm() != null;
            return new LinhaDetalhada(s.getCodigo(), s.getTipo(), s.getStatus(), s.getEmitidaEm(),
                    foiAtendida ? s.getInicioAtendimentoEm() : null,
                    foiAtendida && s.getGuiche() != null ? s.getGuiche().getNumero() : null);
        }).toList();

        List<LinhaAuditoria> auditoria = lista.stream()
                .filter(s -> s.getPrimeiraChamadaEm() != null)
                .sorted(Comparator.comparing(Senha::getPrimeiraChamadaEm))
                .map(s -> new LinhaAuditoria(
                        s.getAtendente() == null ? null : s.getAtendente().getNome(),
                        s.getGuiche() == null ? null : s.getGuiche().getNumero(),
                        s.getCodigo(), s.getStatus(), s.getPrimeiraChamadaEm(), s.getSegundaChamadaEm(),
                        s.getInicioAtendimentoEm(), s.getFimAtendimentoEm()))
                .toList();

        return new Relatorio(tipoRelatorio, inicio, fim, LocalDateTime.now(clock), resumo, desempenho, detalhado, auditoria);
    }

    private static Map<TipoSenha, Long> contarPorTipo(List<Senha> lista) {
        Map<TipoSenha, Long> mapa = new EnumMap<>(TipoSenha.class);
        for (TipoSenha t : TipoSenha.values()) {
            mapa.put(t, contar(lista, s -> s.getTipo() == t));
        }
        return mapa;
    }

    private static long contar(List<Senha> lista, Predicate<Senha> filtro) {
        return lista.stream().filter(filtro).count();
    }

    private static Double mediaMinutos(Stream<Senha> stream,
                                       java.util.function.Function<Senha, LocalDateTime> de,
                                       java.util.function.Function<Senha, LocalDateTime> ate) {
        OptionalDouble media = stream
                .filter(s -> de.apply(s) != null && ate.apply(s) != null)
                .mapToLong(s -> Duration.between(de.apply(s), ate.apply(s)).toSeconds())
                .average();
        return media.isPresent() ? arredondar(media.getAsDouble() / 60.0) : null;
    }

    private static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
