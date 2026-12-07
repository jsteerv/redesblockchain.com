package com.redesblockchain.modules.engagement.infrastructure;

import com.redesblockchain.modules.engagement.application.VisitaDiaria;
import com.redesblockchain.modules.engagement.application.VisitasArticulo;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Contador de visitas con SQL nativo.
 *
 * <p>El incremento es un unico INSERT ... ON CONFLICT: dos visitas simultaneas al mismo
 * articulo se suman las dos sin bloquear la fila. Con JPA habria que leer, sumar y
 * escribir, y una visita podria pisar a la otra.
 */
@Repository
public class PageViewDao {
    private static final String REGISTRAR = """
            INSERT INTO page_view (article_id, view_date, views) VALUES (:articuloId, :fecha, 1)
            ON CONFLICT (article_id, view_date) DO UPDATE SET views = page_view.views + 1
            """;
    private static final String TOTAL_DESDE = """
            SELECT COALESCE(SUM(views), 0) FROM page_view WHERE view_date >= :desde
            """;
    private static final String POR_DIA_DESDE = """
            SELECT view_date, SUM(views) AS visitas
            FROM page_view
            WHERE view_date >= :desde
            GROUP BY view_date
            ORDER BY view_date
            """;
    private static final String POR_ARTICULO_DESDE = """
            SELECT a.id, a.title, a.slug, SUM(p.views) AS visitas
            FROM page_view p
            JOIN article a ON a.id = p.article_id
            WHERE p.view_date >= :desde
            GROUP BY a.id, a.title, a.slug
            ORDER BY visitas DESC, a.title
            LIMIT :limite
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public PageViewDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void registrar(Long articuloId, LocalDate fecha) {
        jdbc.update(REGISTRAR, new MapSqlParameterSource()
                .addValue("articuloId", articuloId)
                .addValue("fecha", fecha));
    }

    public long totalDesde(LocalDate desde) {
        Long total = jdbc.queryForObject(TOTAL_DESDE, new MapSqlParameterSource("desde", desde), Long.class);
        return total == null ? 0 : total;
    }

    public List<VisitaDiaria> porDiaDesde(LocalDate desde) {
        return jdbc.query(POR_DIA_DESDE, new MapSqlParameterSource("desde", desde),
                (fila, numero) -> new VisitaDiaria(fila.getObject("view_date", LocalDate.class),
                        fila.getLong("visitas")));
    }

    public List<VisitasArticulo> porArticuloDesde(LocalDate desde, int limite) {
        return jdbc.query(POR_ARTICULO_DESDE, new MapSqlParameterSource()
                        .addValue("desde", desde)
                        .addValue("limite", limite),
                (fila, numero) -> new VisitasArticulo(fila.getLong("id"), fila.getString("title"),
                        fila.getString("slug"), fila.getLong("visitas")));
    }
}
