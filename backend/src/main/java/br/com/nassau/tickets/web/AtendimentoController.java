package br.com.nassau.tickets.web;

import br.com.nassau.tickets.security.UsuarioAutenticado;
import br.com.nassau.tickets.service.AtendimentoService;
import br.com.nassau.tickets.web.dto.Dtos.ChamarProximaRequest;
import br.com.nassau.tickets.web.dto.Dtos.SenhaResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Guichê (Agente Atendente, requer login). */
@RestController
@RequestMapping("/api/atendimentos")
public class AtendimentoController {

    private final AtendimentoService atendimento;

    public AtendimentoController(AtendimentoService atendimento) {
        this.atendimento = atendimento;
    }

    @PostMapping("/chamar-proxima")
    public SenhaResponse chamarProxima(@Valid @RequestBody ChamarProximaRequest req,
                                       @AuthenticationPrincipal UsuarioAutenticado logado) {
        return atendimento.chamarProxima(req.guicheId(), logado);
    }

    @PostMapping("/{senhaId}/chamar-novamente")
    public SenhaResponse chamarNovamente(@PathVariable Long senhaId, @AuthenticationPrincipal UsuarioAutenticado logado) {
        return atendimento.chamarNovamente(senhaId, logado);
    }

    @PostMapping("/{senhaId}/iniciar")
    public SenhaResponse iniciar(@PathVariable Long senhaId, @AuthenticationPrincipal UsuarioAutenticado logado) {
        return atendimento.iniciar(senhaId, logado);
    }

    @PostMapping("/{senhaId}/finalizar")
    public SenhaResponse finalizar(@PathVariable Long senhaId, @AuthenticationPrincipal UsuarioAutenticado logado) {
        return atendimento.finalizar(senhaId, logado);
    }

    @PostMapping("/{senhaId}/nao-compareceu")
    public SenhaResponse naoCompareceu(@PathVariable Long senhaId, @AuthenticationPrincipal UsuarioAutenticado logado) {
        return atendimento.naoCompareceu(senhaId, logado);
    }

    /** Senha atualmente no guichê; 204 quando o guichê está livre. */
    @GetMapping("/guiche/{guicheId}/atual")
    public ResponseEntity<SenhaResponse> atual(@PathVariable Long guicheId) {
        return atendimento.atual(guicheId).map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
    }
}
