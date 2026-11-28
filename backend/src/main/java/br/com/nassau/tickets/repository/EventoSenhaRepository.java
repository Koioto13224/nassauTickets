package br.com.nassau.tickets.repository;

import br.com.nassau.tickets.domain.EventoSenha;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoSenhaRepository extends JpaRepository<EventoSenha, Long> {

    List<EventoSenha> findBySenhaIdOrderByOcorridoEmAscIdAsc(Long senhaId);
}
