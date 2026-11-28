package br.com.nassau.tickets.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Dispara o encerramento do expediente todos os dias às 17h (configurável). */
@Component
public class EncerramentoAgendado {

    private static final Logger log = LoggerFactory.getLogger(EncerramentoAgendado.class);

    private final ExpedienteService expediente;

    public EncerramentoAgendado(ExpedienteService expediente) {
        this.expediente = expediente;
    }

    @Scheduled(cron = "${atendimento.expediente.cron-encerramento}", zone = "${atendimento.zona}")
    public void executar() {
        try {
            expediente.encerrar();
        } catch (RuntimeException e) {
            log.error("Falha ao encerrar o expediente automaticamente", e);
        }
    }
}
