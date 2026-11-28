package br.com.nassau.tickets.service;

import br.com.nassau.tickets.domain.TipoSenha;
import br.com.nassau.tickets.web.exception.NegocioException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;

/**
 * Gera a sequência diária (SQ) por tipo de senha. O UPSERT do PostgreSQL é atômico,
 * então dois totens emitindo ao mesmo tempo nunca recebem o mesmo número.
 */
@Service
public class SequenciaService {

    public static final int MAXIMO_DIARIO = 999;

    private static final String SQL = """
            INSERT INTO sequencia_diaria (data_referencia, tipo, ultimo) VALUES (?, ?, 1)
            ON CONFLICT (data_referencia, tipo)
            DO UPDATE SET ultimo = sequencia_diaria.ultimo + 1
            RETURNING ultimo
            """;

    private final JdbcTemplate jdbc;

    public SequenciaService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public int proximo(LocalDate data, TipoSenha tipo) {
        Integer valor = jdbc.queryForObject(SQL, Integer.class, Date.valueOf(data), tipo.name());
        if (valor == null || valor > MAXIMO_DIARIO) {
            throw NegocioException.invalido("Limite diário de " + MAXIMO_DIARIO + " senhas do tipo " + tipo + " atingido.");
        }
        return valor;
    }
}
