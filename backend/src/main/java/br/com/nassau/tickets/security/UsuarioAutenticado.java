package br.com.nassau.tickets.security;

import br.com.nassau.tickets.domain.Perfil;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

/** Dados do usuário logado disponíveis nos controllers via @AuthenticationPrincipal. */
public record UsuarioAutenticado(Long id, String login, String nome, Perfil perfil) {

    /** O gestor também possui o perfil de atendente. */
    public List<GrantedAuthority> authorities() {
        if (perfil == Perfil.GESTOR) {
            return List.of(new SimpleGrantedAuthority("ROLE_GESTOR"), new SimpleGrantedAuthority("ROLE_ATENDENTE"));
        }
        return List.of(new SimpleGrantedAuthority("ROLE_ATENDENTE"));
    }
}
