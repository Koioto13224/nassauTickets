package br.com.nassau.tickets.repository;

import br.com.nassau.tickets.domain.Senha;
import br.com.nassau.tickets.domain.StatusSenha;
import br.com.nassau.tickets.domain.TipoSenha;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SenhaRepository extends JpaRepository<Senha, Long> {

    Optional<Senha> findByCodigo(String codigo);

    /** Senha mais antiga de um tipo aguardando na fila do dia. */
    Optional<Senha> findFirstByDataReferenciaAndTipoAndStatusOrderBySequenciaAsc(
            LocalDate data, TipoSenha tipo, StatusSenha status);

    List<Senha> findByDataReferenciaAndTipoAndStatusOrderBySequenciaAsc(
            LocalDate data, TipoSenha tipo, StatusSenha status);

    long countByDataReferenciaAndTipoAndStatus(LocalDate data, TipoSenha tipo, StatusSenha status);

    List<Senha> findByGuicheIdAndStatusIn(Long guicheId, Collection<StatusSenha> status);

    /** Últimas senhas chamadas (painel). */
    List<Senha> findByDataReferenciaAndUltimaChamadaEmIsNotNullOrderByUltimaChamadaEmDesc(
            LocalDate data, Pageable pageable);

    List<Senha> findByStatusAndDataReferenciaLessThanEqual(StatusSenha status, LocalDate data);

    @Query("""
            select s from Senha s
            left join fetch s.guiche
            left join fetch s.atendente
            where s.dataReferencia between :inicio and :fim
            order by s.emitidaEm, s.id
            """)
    List<Senha> buscarPorPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
