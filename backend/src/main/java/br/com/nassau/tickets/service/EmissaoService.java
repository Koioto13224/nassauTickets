package br.com.nassau.tickets.service;

import br.com.nassau.tickets.domain.Senha;
import br.com.nassau.tickets.domain.StatusSenha;
import br.com.nassau.tickets.domain.TipoSenha;
import br.com.nassau.tickets.repository.EventoSenhaRepository;
import br.com.nassau.tickets.repository.SenhaRepository;
import br.com.nassau.tickets.web.dto.Dtos.EventoResponse;
import br.com.nassau.tickets.web.dto.Dtos.FilaResponse;
import br.com.nassau.tickets.web.dto.Dtos.SenhaEmitidaResponse;
import br.com.nassau.tickets.web.dto.Dtos.SenhaResponse;
import br.com.nassau.tickets.web.exception.NegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Agente Sistema atendendo o Agente Cliente no totem: emissão e consulta de senhas. */
@Service
public class EmissaoService {

    private final SenhaRepository senhas;
    private final EventoSenhaRepository eventos;
    private final SequenciaService sequencias;
    private final HistoricoService historico;
    private final ExpedienteService expediente;
    private final Clock clock;

    public EmissaoService(SenhaRepository senhas, EventoSenhaRepository eventos, SequenciaService sequencias,
                          HistoricoService historico, ExpedienteService expediente, Clock clock) {
        this.senhas = senhas;
        this.eventos = eventos;
        this.sequencias = sequencias;
        this.historico = historico;
        this.expediente = expediente;
        this.clock = clock;
    }

    @Transactional
    public SenhaEmitidaResponse emitir(TipoSenha tipo) {
        LocalDateTime agora = LocalDateTime.now(clock);
        expediente.validarEmissao(agora);
        LocalDate hoje = agora.toLocalDate();

        long aFrente = senhas.countByDataReferenciaAndTipoAndStatus(hoje, tipo, StatusSenha.AGUARDANDO);
        int sequencia = sequencias.proximo(hoje, tipo);

        Senha senha = senhas.save(new Senha(tipo, sequencia, hoje, agora));
        historico.registrar(senha, null, agora, null, null, "Emitida no totem");
        StatusSenha anterior = senha.alterarStatus(StatusSenha.AGUARDANDO);
        historico.registrar(senha, anterior, agora, null, null, "Entrou na fila");

        return new SenhaEmitidaResponse(senha.getId(), senha.getCodigo(), senha.getNumeroCurto(), tipo,
                tipo.getDescricao(), agora, aFrente);
    }

    @Transactional(readOnly = true)
    public SenhaResponse buscar(String codigo) {
        return SenhaResponse.de(porCodigo(codigo));
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> historico(String codigo) {
        Senha s = porCodigo(codigo);
        return eventos.findBySenhaIdOrderByOcorridoEmAscIdAsc(s.getId()).stream()
                .map(e -> new EventoResponse(e.getStatusAnterior(), e.getStatusNovo(), e.getOcorridoEm(), e.getObservacao()))
                .toList();
    }

    @Transactional(readOnly = true)
    public FilaResponse fila() {
        LocalDate hoje = LocalDate.now(clock);
        Map<TipoSenha, Long> porTipo = new EnumMap<>(TipoSenha.class);
        long total = 0;
        for (TipoSenha t : TipoSenha.values()) {
            long qtd = senhas.countByDataReferenciaAndTipoAndStatus(hoje, t, StatusSenha.AGUARDANDO);
            porTipo.put(t, qtd);
            total += qtd;
        }
        return new FilaResponse(hoje, porTipo, total);
    }

    private Senha porCodigo(String codigo) {
        return senhas.findByCodigo(codigo.trim().toUpperCase())
                .orElseThrow(() -> NegocioException.naoEncontrado("Senha " + codigo + " não encontrada."));
    }
}
