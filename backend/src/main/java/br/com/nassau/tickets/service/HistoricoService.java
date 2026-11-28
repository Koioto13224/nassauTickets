package br.com.nassau.tickets.service;

import br.com.nassau.tickets.domain.EventoSenha;
import br.com.nassau.tickets.domain.Guiche;
import br.com.nassau.tickets.domain.Senha;
import br.com.nassau.tickets.domain.StatusSenha;
import br.com.nassau.tickets.domain.Usuario;
import br.com.nassau.tickets.repository.EventoSenhaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/** Registra cada mudança de estado das senhas (auditoria). */
@Service
public class HistoricoService {

    private final EventoSenhaRepository eventos;

    public HistoricoService(EventoSenhaRepository eventos) {
        this.eventos = eventos;
    }

    public void registrar(Senha senha, StatusSenha anterior, LocalDateTime quando,
                          Usuario usuario, Guiche guiche, String observacao) {
        eventos.save(new EventoSenha(senha, anterior, senha.getStatus(), quando, usuario, guiche, observacao));
    }
}
