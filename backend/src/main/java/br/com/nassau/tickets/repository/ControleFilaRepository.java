package br.com.nassau.tickets.repository;

import br.com.nassau.tickets.domain.ControleFila;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ControleFilaRepository extends JpaRepository<ControleFila, Short> {

    /** SELECT ... FOR UPDATE: apenas uma transação por vez decide a próxima senha. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ControleFila c where c.id = 1")
    ControleFila travar();
}
