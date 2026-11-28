package br.com.nassau.tickets.service;

import br.com.nassau.tickets.config.AtendimentoProperties;
import br.com.nassau.tickets.domain.Senha;
import br.com.nassau.tickets.repository.SenhaRepository;
import br.com.nassau.tickets.web.dto.Dtos.ChamadaPainelResponse;
import br.com.nassau.tickets.web.dto.Dtos.PainelResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Painel de chamadas: mostra apenas as últimas senhas chamadas (nunca a próxima da fila,
 * pois uma nova senha pode ser emitida antes do atendente acionar a próxima chamada).
 */
@Service
public class PainelService {

    private final SenhaRepository senhas;
    private final AtendimentoProperties props;
    private final Clock clock;

    public PainelService(SenhaRepository senhas, AtendimentoProperties props, Clock clock) {
        this.senhas = senhas;
        this.props = props;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PainelResponse painel() {
        LocalDateTime agora = LocalDateTime.now(clock);
        List<ChamadaPainelResponse> ultimas = senhas
                .findByDataReferenciaAndUltimaChamadaEmIsNotNullOrderByUltimaChamadaEmDesc(
                        agora.toLocalDate(), PageRequest.of(0, props.getPainel().getQuantidade()))
                .stream().map(this::paraPainel).toList();
        return new PainelResponse(agora, ultimas.isEmpty() ? null : ultimas.getFirst(), ultimas);
    }

    private ChamadaPainelResponse paraPainel(Senha s) {
        boolean ultimaChamada = s.getSegundaChamadaEm() != null;
        Integer guiche = s.getGuiche() == null ? null : s.getGuiche().getNumero();
        return new ChamadaPainelResponse(s.getCodigo(), s.getNumeroCurto(), s.getTipo(), s.getTipo().getDescricao(),
                guiche, s.getUltimaChamadaEm(), ultimaChamada, s.getStatus(), mensagemAudio(s, guiche, ultimaChamada));
    }

    /** Texto para o áudio da chamada (sintetizado no frontend): prioridade, senha e guichê. */
    static String mensagemAudio(Senha s, Integer guiche, boolean ultimaChamada) {
        String tipo = s.getTipo().name();
        String numero = tipo.charAt(0) + " " + tipo.charAt(1) + " " + s.getSequencia();
        String texto = "Senha " + s.getTipo().getDescricao().toLowerCase() + ", " + numero + ", guichê " + guiche + ".";
        return ultimaChamada ? "Última chamada. " + texto : texto;
    }
}
