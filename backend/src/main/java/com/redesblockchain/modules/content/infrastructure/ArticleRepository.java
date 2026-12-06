package com.redesblockchain.modules.content.infrastructure;

import com.redesblockchain.modules.content.domain.Article;
import com.redesblockchain.modules.content.domain.ArticleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    /**
     * Listado paginado de publicados. El indice parcial idx_article_published cubre el
     * ORDER BY; la categoria se trae en la misma consulta para no caer en N+1.
     */
    @Query(value = """
            SELECT a FROM Article a
            LEFT JOIN FETCH a.category
            WHERE a.status = :estado
            ORDER BY a.publishedAt DESC
            """,
            countQuery = "SELECT COUNT(a) FROM Article a WHERE a.status = :estado")
    Page<Article> findByStatus(@Param("estado") ArticleStatus estado, Pageable pageable);

    @Query(value = """
            SELECT a FROM Article a
            JOIN FETCH a.category c
            WHERE a.status = :estado AND c.slug = :categoria
            ORDER BY a.publishedAt DESC
            """,
            countQuery = """
            SELECT COUNT(a) FROM Article a JOIN a.category c
            WHERE a.status = :estado AND c.slug = :categoria
            """)
    Page<Article> findByStatusAndCategorySlug(@Param("estado") ArticleStatus estado,
                                              @Param("categoria") String categoria,
                                              Pageable pageable);

    @Query(value = """
            SELECT DISTINCT a FROM Article a
            LEFT JOIN FETCH a.category
            JOIN a.tags t
            WHERE a.status = :estado AND t.slug = :etiqueta
            ORDER BY a.publishedAt DESC
            """,
            countQuery = """
            SELECT COUNT(DISTINCT a) FROM Article a JOIN a.tags t
            WHERE a.status = :estado AND t.slug = :etiqueta
            """)
    Page<Article> findByStatusAndTagSlug(@Param("estado") ArticleStatus estado,
                                         @Param("etiqueta") String etiqueta,
                                         Pageable pageable);

    /**
     * Listado del panel, de cualquier estado. La categoria se trae en la misma consulta;
     * las etiquetas van en lote (BatchSize en Article.tags) para no caer en N+1.
     */
    @Query(value = """
            SELECT a FROM Article a
            LEFT JOIN FETCH a.category
            ORDER BY a.updatedAt DESC
            """,
            countQuery = "SELECT COUNT(a) FROM Article a")
    Page<Article> findAllByOrderByUpdatedAtDesc(Pageable pageable);

    @Query(value = """
            SELECT a FROM Article a
            LEFT JOIN FETCH a.category
            WHERE a.status = :estado
            ORDER BY a.updatedAt DESC
            """,
            countQuery = "SELECT COUNT(a) FROM Article a WHERE a.status = :estado")
    Page<Article> findByStatusOrderByUpdatedAtDesc(@Param("estado") ArticleStatus estado, Pageable pageable);

    /**
     * Listado del panel filtrado por texto: titulo o slug que lo contengan. Busca en
     * cualquier estado, asi que no sirve el indice de texto completo (solo cubre lo
     * publicado) y se queda en un LIKE; el volumen del panel es pequeno.
     */
    @Query(value = """
            SELECT a FROM Article a
            LEFT JOIN FETCH a.category
            WHERE lower(a.title) LIKE lower(concat('%', :texto, '%'))
               OR lower(a.slug) LIKE lower(concat('%', :texto, '%'))
            ORDER BY a.updatedAt DESC
            """,
            countQuery = """
            SELECT COUNT(a) FROM Article a
            WHERE lower(a.title) LIKE lower(concat('%', :texto, '%'))
               OR lower(a.slug) LIKE lower(concat('%', :texto, '%'))
            """)
    Page<Article> findByTextoOrderByUpdatedAtDesc(@Param("texto") String texto, Pageable pageable);

    @Query(value = """
            SELECT a FROM Article a
            LEFT JOIN FETCH a.category
            WHERE a.status = :estado
              AND (lower(a.title) LIKE lower(concat('%', :texto, '%'))
                   OR lower(a.slug) LIKE lower(concat('%', :texto, '%')))
            ORDER BY a.updatedAt DESC
            """,
            countQuery = """
            SELECT COUNT(a) FROM Article a
            WHERE a.status = :estado
              AND (lower(a.title) LIKE lower(concat('%', :texto, '%'))
                   OR lower(a.slug) LIKE lower(concat('%', :texto, '%')))
            """)
    Page<Article> findByStatusAndTextoOrderByUpdatedAtDesc(@Param("estado") ArticleStatus estado,
                                                           @Param("texto") String texto, Pageable pageable);

    long countByStatus(ArticleStatus estado);

    boolean existsBySlug(String slug);

    /** Detalle: categoria y etiquetas en una sola consulta. */
    @Query("""
            SELECT a FROM Article a
            LEFT JOIN FETCH a.category
            LEFT JOIN FETCH a.tags
            WHERE a.slug = :slug AND a.status = :estado
            """)
    Optional<Article> findBySlugAndStatus(@Param("slug") String slug,
                                          @Param("estado") ArticleStatus estado);
}
