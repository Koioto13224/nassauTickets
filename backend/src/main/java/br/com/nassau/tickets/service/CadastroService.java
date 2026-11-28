package br.com.nassau.tickets.service;

import br.com.nassau.tickets.domain.Guiche;
import br.com.nassau.tickets.domain.Usuario;
import br.com.nassau.tickets.repository.GuicheRepository;
import br.com.nassau.tickets.repository.UsuarioRepository;
import br.com.nassau.tickets.security.JwtService;
import br.com.nassau.tickets.web.dto.Dtos.GuicheRequest;
import br.com.nassau.tickets.web.dto.Dtos.GuicheResponse;
import br.com.nassau.tickets.web.dto.Dtos.LoginRequest;
import br.com.nassau.tickets.web.dto.Dtos.LoginResponse;
import br.com.nassau.tickets.web.dto.Dtos.UsuarioRequest;
import br.com.nassau.tickets.web.dto.Dtos.UsuarioResponse;
import br.com.nassau.tickets.web.dto.Dtos.UsuarioUpdateRequest;
import br.com.nassau.tickets.web.exception.NegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Login e cadastros (usuários e guichês) mantidos pelo gestor. */
@Service
public class CadastroService {

    private final UsuarioRepository usuarios;
    private final GuicheRepository guiches;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public CadastroService(UsuarioRepository usuarios, GuicheRepository guiches,
                           PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.guiches = guiches;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    // ---------------- Login ----------------

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        Usuario u = usuarios.findByLogin(req.login().trim())
                .filter(Usuario::isAtivo)
                .filter(x -> encoder.matches(req.senha(), x.getSenhaHash()))
                .orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED, "Login ou senha inválidos."));
        JwtService.TokenGerado token = jwt.gerar(u);
        return new LoginResponse(token.token(), "Bearer", token.expiraEm(), UsuarioResponse.de(u));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse usuario(Long id) {
        return UsuarioResponse.de(buscarUsuario(id));
    }

    // ---------------- Usuários ----------------

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarUsuarios() {
        return usuarios.findAll().stream().map(UsuarioResponse::de).toList();
    }

    @Transactional
    public UsuarioResponse criarUsuario(UsuarioRequest req) {
        String login = req.login().trim();
        if (usuarios.existsByLogin(login)) {
            throw NegocioException.conflito("Já existe um usuário com o login " + login + ".");
        }
        return UsuarioResponse.de(usuarios.save(
                new Usuario(req.nome().trim(), login, encoder.encode(req.senha()), req.perfil())));
    }

    @Transactional
    public UsuarioResponse atualizarUsuario(Long id, UsuarioUpdateRequest req) {
        Usuario u = buscarUsuario(id);
        u.setNome(req.nome().trim());
        u.setPerfil(req.perfil());
        if (req.ativo() != null) {
            u.setAtivo(req.ativo());
        }
        if (req.senha() != null && !req.senha().isBlank()) {
            u.setSenhaHash(encoder.encode(req.senha()));
        }
        return UsuarioResponse.de(u);
    }

    /** Usuários não são apagados (preserva a auditoria): apenas desativados. */
    @Transactional
    public void desativarUsuario(Long id, Long idLogado) {
        if (id.equals(idLogado)) {
            throw NegocioException.invalido("Você não pode desativar o próprio usuário.");
        }
        buscarUsuario(id).setAtivo(false);
    }

    // ---------------- Guichês ----------------

    @Transactional(readOnly = true)
    public List<GuicheResponse> listarGuiches(boolean somenteAtivos) {
        List<Guiche> lista = somenteAtivos ? guiches.findByAtivoTrueOrderByNumeroAsc() : guiches.findAllByOrderByNumeroAsc();
        return lista.stream().map(GuicheResponse::de).toList();
    }

    @Transactional
    public GuicheResponse criarGuiche(GuicheRequest req) {
        if (guiches.existsByNumero(req.numero())) {
            throw NegocioException.conflito("Já existe o guichê " + req.numero() + ".");
        }
        Guiche g = new Guiche(req.numero(), req.descricao() == null ? "Guichê " + req.numero() : req.descricao());
        if (req.ativo() != null) {
            g.setAtivo(req.ativo());
        }
        return GuicheResponse.de(guiches.save(g));
    }

    @Transactional
    public GuicheResponse atualizarGuiche(Long id, GuicheRequest req) {
        Guiche g = buscarGuiche(id);
        if (!g.getNumero().equals(req.numero()) && guiches.existsByNumero(req.numero())) {
            throw NegocioException.conflito("Já existe o guichê " + req.numero() + ".");
        }
        g.setNumero(req.numero());
        if (req.descricao() != null) {
            g.setDescricao(req.descricao());
        }
        if (req.ativo() != null) {
            g.setAtivo(req.ativo());
        }
        return GuicheResponse.de(g);
    }

    @Transactional
    public void desativarGuiche(Long id) {
        buscarGuiche(id).setAtivo(false);
    }

    private Usuario buscarUsuario(Long id) {
        return usuarios.findById(id).orElseThrow(() -> NegocioException.naoEncontrado("Usuário " + id + " não encontrado."));
    }

    private Guiche buscarGuiche(Long id) {
        return guiches.findById(id).orElseThrow(() -> NegocioException.naoEncontrado("Guichê " + id + " não encontrado."));
    }
}
