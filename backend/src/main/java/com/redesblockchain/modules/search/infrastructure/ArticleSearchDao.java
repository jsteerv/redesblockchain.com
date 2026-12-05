package com.redesblockchain.modules.search.infrastructure;

import com.redesblockchain.modules.search.application.SearchResult;
import com.redesblockchain.shared.web.Fechas;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Busqueda de texto completo sobre articulos con SQL nativo.
 *
 * <p>Se usa SQL nativo y no JPA porque la consulta necesita tsquery, ts_rank y el
 * indice GIN sobre search_vector: son funciones y operadores propios de PostgreSQL
 * que no se expresan en JPQL.
 *
 * <p>La consulta pasa por rbc_sin_tildes, la misma funcion que usa la columna
 * generada search_vector (V4__busqueda_sin_tildes.sql): si una cambia, cambia la otra.
 */
@Repository
public class ArticleSearchDao {

    private static final String CONSULTA = """
            SELECT a.title, a.slug, a.summary, a.published_at, c.name AS category_name,
                   ts_rank(a.search_vector, q.query) AS relevancia
            FROM article a
            CROSS JOIN (SELECT websearch_to_tsquery('spanish', rbc_sin_tildes(:consulta)) AS query) q
            LEFT JOIN category c ON c.id = a.category_id
            WHERE a.status = 'PUBLICADO'
              AND a.search_vector @@ q.query
            ORDER BY relevancia DESC, a.published_at DESC
            LIMIT :limite OFFSET :desplazamiento
            """;

    private static final String TOTAL = """
            SELECT COUNT(*)
            FROM article a
            CROSS JOIN (SELECT websearch_to_tsquery('spanish', rbc_sin_tildes(:consulta)) AS query) q
            WHERE a.status = 'PUBLICADO'
              AND a.search_vector @@ q.query
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public ArticleSearchDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<SearchResult> buscar(String consulta, int limite, int desplazamiento) {
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("consulta", consulta)
                .addValue("limite", limite)
                .addValue("desplazamiento", desplazamiento);
        return jdbc.query(CONSULTA, parametros, (fila, numero) -> new SearchResult(
                fila.getString("title"),
                fila.getString("slug"),
                fila.getString("summary"),
                Fechas.enEspanol(fila.getObject("published_at", OffsetDateTime.class).toInstant()),
                fila.getString("category_name"),
                fila.getDouble("relevancia")));
    }

    public long contar(String consulta) {
        Long total = jdbc.queryForObject(TOTAL, new MapSqlParameterSource("consulta", consulta), Long.class);
        return total == null ? 0 : total;
    }
}
