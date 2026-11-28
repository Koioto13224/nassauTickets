package br.com.nassau.tickets.repository;

import br.com.nassau.tickets.domain.Guiche;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuicheRepository extends JpaRepository<Guiche, Long> {

    boolean existsByNumero(Integer numero);

    List<Guiche> findAllByOrderByNumeroAsc();

    List<Guiche> findByAtivoTrueOrderByNumeroAsc();
}
