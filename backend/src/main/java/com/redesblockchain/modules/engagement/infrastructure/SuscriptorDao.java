package com.redesblockchain.modules.engagement.infrastructure;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Alta de newsletter con SQL nativo.
 *
 * <p>INSERT ... ON CONFLICT DO NOTHING hace el alta idempotente tambien cuando dos
 * peticiones llegan a la vez con el mismo correo: la segunda no falla contra la restriccion
 * de unicidad, simplemente no inserta.
 */
@Repository
public class SuscriptorDao {
    private static final String INSERTAR_SI_NO_EXISTE = """
            INSERT INTO subscriber (email, status, created_at) VALUES (:correo, 'ACTIVO', :ahora)
            ON CONFLICT (email) DO NOTHING
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public SuscriptorDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insertarSiNoExiste(String correo, Instant ahora) {
        // El driver no deduce el tipo de un Instant: se le pasa como TIMESTAMPTZ.
        jdbc.update(INSERTAR_SI_NO_EXISTE, new MapSqlParameterSource()
                .addValue("correo", correo)
                .addValue("ahora", OffsetDateTime.ofInstant(ahora, ZoneOffset.UTC)));
    }
}
