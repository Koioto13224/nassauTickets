package br.com.nassau.tickets.service;

import br.com.nassau.tickets.domain.ControleFila;
import br.com.nassau.tickets.domain.Senha;
import br.com.nassau.tickets.domain.StatusSenha;
import br.com.nassau.tickets.domain.TipoSenha;
import br.com.nassau.tickets.repository.ControleFilaRepository;
import br.com.nassau.tickets.repository.SenhaRepository;
import br.com.nassau.tickets.web.dto.Dtos.ProximasResponse;
import br.com.nassau.tickets.web.dto.Dtos.SenhaFilaResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Prevê a ordem em que as senhas que estão aguardando serão chamadas, aplicando a mesma
 * {@link PoliticaPrioridade} do atendimento a partir do último tipo chamado.
 * É uma previsão: uma senha emitida depois (ex.: uma SP) pode mudar a ordem.
 */
@Service
public class PrevisaoFilaService {

    private final SenhaRepository senhas;
    private final ControleFilaRepository controleFila;
    private final Clock clock;

    public PrevisaoFilaService(SenhaRepository senhas, ControleFilaRepository controleFila, Clock clock) {
        this.senhas = senhas;
        this.controleFila = controleFila;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public ProximasResponse prever(int limite) {
        LocalDateTime agora = LocalDateTime.now(clock);
        LocalDate hoje = agora.toLocalDate();

        Map<TipoSenha, Deque<Senha>> filas = new EnumMap<>(TipoSenha.class);
        long total = 0;
        for (TipoSenha tipo : TipoSenha.values()) {
            List<Senha> aguardando = senhas.findByDataReferenciaAndTipoAndStatusOrderBySequenciaAsc(
                    hoje, tipo, StatusSenha.AGUARDANDO);
            filas.put(tipo, new ArrayDeque<>(aguardando));
            total += aguardando.size();
        }

        TipoSenha ultimo = controleFila.findById(ControleFila.ID_UNICO)
                .map(ControleFila::getUltimoTipoChamado).orElse(null);
        List<SenhaFilaResponse> ordem = new ArrayList<>();
        while (ordem.size() < limite) {
            Senha proxima = null;
            for (TipoSenha tipo : PoliticaPrioridade.ordemDeBusca(ultimo)) {
                proxima = filas.get(tipo).pollFirst();
                if (proxima != null) break;
            }
            if (proxima == null) break;
            ultimo = proxima.getTipo();
            ordem.add(new SenhaFilaResponse(ordem.size() + 1, proxima.getCodigo(), proxima.getNumeroCurto(),
                    proxima.getTipo(), proxima.getTipo().getDescricao(), proxima.getEmitidaEm()));
        }

        SenhaFilaResponse primeira = ordem.isEmpty() ? null : ordem.getFirst();
        List<SenhaFilaResponse> demais = ordem.size() > 1 ? ordem.subList(1, ordem.size()) : List.of();
        return new ProximasResponse(primeira, demais, total, agora);
    }
}
