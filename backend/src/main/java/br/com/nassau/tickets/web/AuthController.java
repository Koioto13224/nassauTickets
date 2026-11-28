package br.com.nassau.tickets.web;

import br.com.nassau.tickets.security.UsuarioAutenticado;
import br.com.nassau.tickets.service.CadastroService;
import br.com.nassau.tickets.web.dto.Dtos.LoginRequest;
import br.com.nassau.tickets.web.dto.Dtos.LoginResponse;
import br.com.nassau.tickets.web.dto.Dtos.UsuarioResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CadastroService cadastro;

    public AuthController(CadastroService cadastro) {
        this.cadastro = cadastro;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return cadastro.login(req);
    }

    @GetMapping("/me")
    public UsuarioResponse eu(@AuthenticationPrincipal UsuarioAutenticado logado) {
        return cadastro.usuario(logado.id());
    }
}
