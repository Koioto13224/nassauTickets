package br.com.nassau.tickets.web;

import br.com.nassau.tickets.service.ExpedienteService;
import br.com.nassau.tickets.service.PainelService;
import br.com.nassau.tickets.web.dto.Dtos.ExpedienteResponse;
import br.com.nassau.tickets.web.dto.Dtos.PainelResponse;
import br.com.nassau.tickets.web.dto.Dtos.StatusResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDateTime;

/** Endpoints públicos de leitura: painel, expediente e saúde da API. */
@RestController
public class PainelController {

    private final PainelService painel;
    private final ExpedienteService expediente;
    private final JdbcTemplate jdbc;
    private final Clock clock;

    public PainelController(PainelService painel, ExpedienteService expediente, JdbcTemplate jdbc, Clock clock) {
        this.painel = painel;
        this.expediente = expediente;
        this.jdbc = jdbc;
        this.clock = clock;
    }

    @GetMapping("/api/painel")
    public PainelResponse painel() {
        return painel.painel();
    }

    @GetMapping("/api/expediente")
    public ExpedienteResponse expediente() {
        return expediente.situacao();
    }

    /** Usado pelo frontend para detectar falhas do backend ou do banco (503 quando o banco cai). */
    @GetMapping("/api/status")
    public ResponseEntity<StatusResponse> status() {
        String banco;
        try {
            jdbc.queryForObject("SELECT 1", Integer.class);
            banco = "UP";
        } catch (RuntimeException e) {
            banco = "DOWN";
        }
        var corpo = new StatusResponse("UP", banco, LocalDateTime.now(clock));
        return ResponseEntity.status("UP".equals(banco) ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(corpo);
    }
}
