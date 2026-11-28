package br.com.nassau.tickets.service;

import br.com.nassau.tickets.config.AtendimentoProperties;
import br.com.nassau.tickets.domain.Guiche;
import br.com.nassau.tickets.domain.Senha;
import br.com.nassau.tickets.domain.StatusSenha;
import br.com.nassau.tickets.domain.TipoSenha;
import br.com.nassau.tickets.domain.Usuario;
import br.com.nassau.tickets.repository.GuicheRepository;
import br.com.nassau.tickets.repository.SenhaRepository;
import br.com.nassau.tickets.repository.UsuarioRepository;
import br.com.nassau.tickets.security.UsuarioAutenticado;
import br.com.nassau.tickets.web.dto.Dtos.SimulacaoRequest;
import br.com.nassau.tickets.web.dto.Dtos.SimulacaoResponse;
import br.com.nassau.tickets.web.exception.NegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Simula um dia de expediente para gerar dados de relatório:
 * <ul>
 *   <li>emissões distribuídas entre 7h e 17h (SG 60%, SP 20%, SE 20%);</li>
 *   <li>chamadas seguindo a mesma {@link PoliticaPrioridade} do atendimento real;</li>
 *   <li>~5% das senhas não comparecem (duas chamadas e depois NAO_COMPARECEU);</li>
 *   <li>tempo de atendimento: SP 15±5 min, SG 5±3 min, SE 1 min (95%) ou 5 min (5%);</li>
 *   <li>senhas restantes às 17h são descartadas.</li>
 * </ul>
 */
@Service
public class SimulacaoService {

    private final SenhaRepository senhas;
    private final GuicheRepository guiches;
    private final UsuarioRepository usuarios;
    private final SequenciaService sequencias;
    private final HistoricoService historico;
    private final AtendimentoProperties props;
    private final Clock clock;

    public SimulacaoService(SenhaRepository senhas, GuicheRepository guiches, UsuarioRepository usuarios,
                            SequenciaService sequencias, HistoricoService historico,
                            AtendimentoProperties props, Clock clock) {
        this.senhas = senhas;
        this.guiches = guiches;
        this.usuarios = usuarios;
        this.sequencias = sequencias;
        this.historico = historico;
        this.props = props;
        this.clock = clock;
    }

    @Transactional
    public SimulacaoResponse simular(SimulacaoRequest req, UsuarioAutenticado logado) {
        LocalDate data = req.data() == null ? LocalDate.now(clock).minusDays(1) : req.data();
        if (!data.isBefore(LocalDate.now(clock))) {
            throw NegocioException.invalido("A simulação só pode ser feita para datas anteriores a hoje, "
                    + "para não interferir na fila real.");
        }
        List<Guiche> ativos = guiches.findByAtivoTrueOrderByNumeroAsc();
        if (ativos.isEmpty()) {
            throw NegocioException.invalido("Cadastre ao menos um guichê ativo para simular.");
        }
        Usuario atendente = usuarios.getReferenceById(logado.id());
        Random rnd = new Random();
        LocalDateTime abertura = data.atTime(props.getExpediente().getInicio());
        LocalDateTime fechamento = data.atTime(props.getExpediente().getFim());
        long minutosExpediente = java.time.Duration.between(abertura, fechamento).toMinutes();

        // 1) Emissões
        List<LocalDateTime> horarios = new ArrayList<>();
        for (int i = 0; i < req.quantidade(); i++) {
            horarios.add(abertura.plusSeconds((long) (rnd.nextDouble() * minutosExpediente * 60)));
        }
        horarios.sort(Comparator.naturalOrder());
        List<Senha> emitidas = new ArrayList<>();
        Map<TipoSenha, Integer> porTipo = new EnumMap<>(TipoSenha.class);
        for (LocalDateTime h : horarios) {
            double r = rnd.nextDouble();
            TipoSenha tipo = r < 0.6 ? TipoSenha.SG : r < 0.8 ? TipoSenha.SP : TipoSenha.SE;
            Senha s = senhas.save(new Senha(tipo, sequencias.proximo(data, tipo), data, h));
            historico.registrar(s, null, h, null, null, "Simulação: emitida");
            historico.registrar(s, s.alterarStatus(StatusSenha.AGUARDANDO), h, null, null, "Simulação: entrou na fila");
            emitidas.add(s);
            porTipo.merge(tipo, 1, Integer::sum);
        }

        // 2) Atendimento: cada guichê fica livre num instante; o mais cedo chama a próxima
        LocalDateTime[] livreEm = new LocalDateTime[ativos.size()];
        java.util.Arrays.fill(livreEm, abertura);
        TipoSenha ultimoTipo = null;
        int atendidas = 0, naoCompareceram = 0;
        while (true) {
            int g = 0;
            for (int i = 1; i < livreEm.length; i++) {
                if (livreEm[i].isBefore(livreEm[g])) g = i;
            }
            LocalDateTime t = livreEm[g];
            if (!t.isBefore(fechamento)) break;

            Senha proxima = escolher(emitidas, t, ultimoTipo);
            if (proxima == null) {
                LocalDateTime proximaEmissao = emitidas.stream()
                        .filter(s -> s.getStatus() == StatusSenha.AGUARDANDO && s.getEmitidaEm().isAfter(t))
                        .map(Senha::getEmitidaEm).min(Comparator.naturalOrder()).orElse(null);
                if (proximaEmissao == null) break;
                livreEm[g] = proximaEmissao;
                continue;
            }
            Guiche guiche = ativos.get(g);
            ultimoTipo = proxima.getTipo();
            historico.registrar(proxima, proxima.chamar(guiche, atendente, t), t, atendente, guiche, "Simulação: chamada");

            if (rnd.nextDouble() < props.getTaxaNaoComparecimento()) {
                LocalDateTime t2 = t.plusMinutes(1);
                historico.registrar(proxima, proxima.chamarNovamente(t2), t2, atendente, guiche, "Simulação: última chamada");
                LocalDateTime t3 = t2.plusMinutes(1);
                historico.registrar(proxima, proxima.marcarNaoCompareceu(t3), t3, atendente, guiche, "Simulação: não compareceu");
                livreEm[g] = t3;
                naoCompareceram++;
            } else {
                LocalDateTime inicio = t.plusSeconds(30);
                LocalDateTime fim = inicio.plusSeconds(duracaoSegundos(proxima.getTipo(), rnd));
                historico.registrar(proxima, proxima.iniciarAtendimento(atendente, inicio), inicio, atendente, guiche, "Simulação: início");
                historico.registrar(proxima, proxima.finalizarAtendimento(fim), fim, atendente, guiche, "Simulação: fim");
                livreEm[g] = fim;
                atendidas++;
            }
        }

        // 3) Fim do expediente: descarta quem ficou na fila
        int descartadas = 0;
        for (Senha s : emitidas) {
            if (s.getStatus() == StatusSenha.AGUARDANDO) {
                historico.registrar(s, s.descartar(fechamento), fechamento, null, null, "Simulação: descartada no encerramento");
                descartadas++;
            }
        }
        return new SimulacaoResponse(data, emitidas.size(), atendidas, naoCompareceram, descartadas, porTipo);
    }

    private static Senha escolher(List<Senha> emitidas, LocalDateTime t, TipoSenha ultimoTipo) {
        for (TipoSenha tipo : PoliticaPrioridade.ordemDeBusca(ultimoTipo)) {
            for (Senha s : emitidas) {
                if (s.getTipo() == tipo && s.getStatus() == StatusSenha.AGUARDANDO && !s.getEmitidaEm().isAfter(t)) {
                    return s;
                }
            }
        }
        return null;
    }

    private static long duracaoSegundos(TipoSenha tipo, Random rnd) {
        return switch (tipo) {
            case SP -> (long) ((15 + (rnd.nextDouble() * 10 - 5)) * 60);
            case SG -> (long) ((5 + (rnd.nextDouble() * 6 - 3)) * 60);
            case SE -> rnd.nextDouble() < 0.95 ? 60 : 300;
        };
    }
}
