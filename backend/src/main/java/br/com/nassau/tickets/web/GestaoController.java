package br.com.nassau.tickets.web;

import br.com.nassau.tickets.security.UsuarioAutenticado;
import br.com.nassau.tickets.service.CadastroService;
import br.com.nassau.tickets.service.ExpedienteService;
import br.com.nassau.tickets.service.RelatorioService;
import br.com.nassau.tickets.service.SimulacaoService;
import br.com.nassau.tickets.web.dto.Dtos.EncerramentoResponse;
import br.com.nassau.tickets.web.dto.Dtos.GuicheRequest;
import br.com.nassau.tickets.web.dto.Dtos.GuicheResponse;
import br.com.nassau.tickets.web.dto.Dtos.SimulacaoRequest;
import br.com.nassau.tickets.web.dto.Dtos.SimulacaoResponse;
import br.com.nassau.tickets.web.dto.Dtos.UsuarioRequest;
import br.com.nassau.tickets.web.dto.Dtos.UsuarioResponse;
import br.com.nassau.tickets.web.dto.Dtos.UsuarioUpdateRequest;
import br.com.nassau.tickets.web.dto.RelatorioDtos.Relatorio;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/** Perfil gestor: cadastros, relatórios e operações de expediente. Listagem de guichês também serve ao atendente. */
@RestController
@RequestMapping("/api")
public class GestaoController {

    private final CadastroService cadastro;
    private final RelatorioService relatorios;
    private final ExpedienteService expediente;
    private final SimulacaoService simulacao;

    public GestaoController(CadastroService cadastro, RelatorioService relatorios,
                            ExpedienteService expediente, SimulacaoService simulacao) {
        this.cadastro = cadastro;
        this.relatorios = relatorios;
        this.expediente = expediente;
        this.simulacao = simulacao;
    }

    // ---------------- Usuários ----------------

    @GetMapping("/usuarios")
    public List<UsuarioResponse> listarUsuarios() {
        return cadastro.listarUsuarios();
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criarUsuario(@Valid @RequestBody UsuarioRequest req) {
        return cadastro.criarUsuario(req);
    }

    @PutMapping("/usuarios/{id}")
    public UsuarioResponse atualizarUsuario(@PathVariable Long id, @Valid @RequestBody UsuarioUpdateRequest req) {
        return cadastro.atualizarUsuario(id, req);
    }

    @DeleteMapping("/usuarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativarUsuario(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado logado) {
        cadastro.desativarUsuario(id, logado.id());
    }

    // ---------------- Guichês ----------------

    @GetMapping("/guiches")
    public List<GuicheResponse> listarGuiches(@RequestParam(defaultValue = "false") boolean somenteAtivos) {
        return cadastro.listarGuiches(somenteAtivos);
    }

    @PostMapping("/guiches")
    @ResponseStatus(HttpStatus.CREATED)
    public GuicheResponse criarGuiche(@Valid @RequestBody GuicheRequest req) {
        return cadastro.criarGuiche(req);
    }

    @PutMapping("/guiches/{id}")
    public GuicheResponse atualizarGuiche(@PathVariable Long id, @Valid @RequestBody GuicheRequest req) {
        return cadastro.atualizarGuiche(id, req);
    }

    @DeleteMapping("/guiches/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativarGuiche(@PathVariable Long id) {
        cadastro.desativarGuiche(id);
    }

    // ---------------- Relatórios ----------------

    /** Ex.: /api/relatorios/diario?data=2026-11-18 (padrão: hoje). */
    @GetMapping("/relatorios/diario")
    public Relatorio diario(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return relatorios.diario(data);
    }

    /** Ex.: /api/relatorios/mensal?mes=2026-11 (padrão: mês atual). */
    @GetMapping("/relatorios/mensal")
    public Relatorio mensal(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
        return relatorios.mensal(mes);
    }

    // ---------------- Expediente e simulação ----------------

    @PostMapping("/expediente/encerrar")
    public EncerramentoResponse encerrarExpediente() {
        return expediente.encerrar();
    }

    @PostMapping("/simulacao")
    @ResponseStatus(HttpStatus.CREATED)
    public SimulacaoResponse simular(@Valid @RequestBody SimulacaoRequest req,
                                     @AuthenticationPrincipal UsuarioAutenticado logado) {
        return simulacao.simular(req, logado);
    }
}
