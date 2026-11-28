package br.com.nassau.tickets.service;

import br.com.nassau.tickets.config.AtendimentoProperties;
import br.com.nassau.tickets.domain.Senha;
import br.com.nassau.tickets.domain.StatusSenha;
import br.com.nassau.tickets.repository.SenhaRepository;
import br.com.nassau.tickets.web.dto.Dtos.EncerramentoResponse;
import br.com.nassau.tickets.web.dto.Dtos.ExpedienteResponse;
import br.com.nassau.tickets.web.exception.NegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** Expediente das 7h às 17h: abertura para emissão e descarte da fila no encerramento. */
@Service
public class ExpedienteService {

    private static final Logger log = LoggerFactory.getLogger(ExpedienteService.class);

    private final AtendimentoProperties props;
    private final SenhaRepository senhas;
    private final HistoricoService historico;
    private final Clock clock;

    public ExpedienteService(AtendimentoProperties props, SenhaRepository senhas,
                             HistoricoService historico, Clock clock) {
        this.props = props;
        this.senhas = senhas;
        this.historico = historico;
        this.clock = clock;
    }

    public boolean estaAberto(LocalDateTime agora) {
        LocalTime hora = agora.toLocalTime();
        var exp = props.getExpediente();
        return !hora.isBefore(exp.getInicio()) && hora.isBefore(exp.getFim());
    }

    public void validarEmissao(LocalDateTime agora) {
        if (props.getExpediente().isValidar() && !estaAberto(agora)) {
            throw NegocioException.invalido("Fora do horário de expediente (" + props.getExpediente().getInicio()
                    + " às " + props.getExpediente().getFim() + "). Não é possível emitir senhas.");
        }
    }

    public ExpedienteResponse situacao() {
        LocalDateTime agora = LocalDateTime.now(clock);
        var exp = props.getExpediente();
        return new ExpedienteResponse(agora, exp.getInicio(), exp.getFim(), estaAberto(agora), exp.isValidar());
    }

    /**
     * Ao final do expediente, senhas que permaneceram na fila são descartadas.
     * Atendimentos já iniciados continuam até serem finalizados pelo atendente.
     */
    @Transactional
    public EncerramentoResponse encerrar() {
        LocalDateTime agora = LocalDateTime.now(clock);
        List<Senha> naFila = senhas.findByStatusAndDataReferenciaLessThanEqual(StatusSenha.AGUARDANDO, agora.toLocalDate());
        for (Senha s : naFila) {
            StatusSenha anterior = s.descartar(agora);
            historico.registrar(s, anterior, agora, null, null, "Descartada no encerramento do expediente");
        }
        log.info("Expediente encerrado: {} senha(s) descartada(s)", naFila.size());
        return new EncerramentoResponse(agora, naFila.size());
    }
}
