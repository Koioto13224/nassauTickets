package br.com.nassau.tickets.web;

import br.com.nassau.tickets.service.EmissaoService;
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

    public SenhaController(EmissaoService emissao) {
        this.emissao = emissao;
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
