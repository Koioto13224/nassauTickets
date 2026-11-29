package br.com.nassau.tickets.web;

import br.com.nassau.tickets.service.EmissaoService;
import br.com.nassau.tickets.service.PrevisaoFilaService;
import br.com.nassau.tickets.web.dto.Dtos.ProximasResponse;
import br.com.nassau.tickets.web.dto.Dtos.EmitirSenhaRequest;
import br.com.nassau.tickets.web.dto.Dtos.EventoResponse;
import br.com.nassau.tickets.web.dto.Dtos.FilaResponse;
import br.com.nassau.tickets.web.dto.Dtos.SenhaEmitidaResponse;
import br.com.nassau.tickets.web.dto.Dtos.SenhaResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Totem (Agente Cliente, anônimo). */
@RestController
@RequestMapping("/api/senhas")
public class SenhaController {

    private final EmissaoService emissao;
    private final PrevisaoFilaService previsao;

    public SenhaController(EmissaoService emissao, PrevisaoFilaService previsao) {
        this.emissao = emissao;
        this.previsao = previsao;
    }

    /** Previsão da próxima senha e das seguintes (ordem estimada pela regra de prioridade). */
    @GetMapping("/proximas")
    public ProximasResponse proximas(@RequestParam(defaultValue = "10") int limite) {
        return previsao.prever(Math.clamp(limite, 1, 50));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SenhaEmitidaResponse emitir(@Valid @RequestBody EmitirSenhaRequest req) {
        return emissao.emitir(req.tipo());
    }

    @GetMapping("/fila")
    public FilaResponse fila() {
        return emissao.fila();
    }

    @GetMapping("/{codigo}")
    public SenhaResponse buscar(@PathVariable String codigo) {
        return emissao.buscar(codigo);
    }

    @GetMapping("/{codigo}/historico")
    public List<EventoResponse> historico(@PathVariable String codigo) {
        return emissao.historico(codigo);
    }
}
