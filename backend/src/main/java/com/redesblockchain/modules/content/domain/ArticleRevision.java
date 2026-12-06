package com.redesblockchain.modules.content.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/**
 * Copia del contenido de un articulo en el momento de crearlo o editarlo. Es el
 * historial editorial: permite ver que se escribio antes y quien lo escribio.
 *
 * <p>Solo se anade: el rol de la aplicacion no puede modificar ni borrar una revision
 * (V6). Inmutable para Hibernate, igual que el rastro de auditoria, para que no emita
 * un UPDATE que la base de datos rechazaria.
 */
@Entity
@Table(name = "article_revision")
@Immutable
public class ArticleRevision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Identificador del articulo y no una relacion: la revision es una foto historica y
     * no necesita navegar al articulo.
     */
    @Column(name = "article_id", nullable = false)
    private Long articleId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "content_md", nullable = false, columnDefinition = "text")
    private String contentMd;

    /** Usuario que guardo esta version; null si lo hizo el sistema (por ejemplo, un seed). */
    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ArticleRevision() {
        // Requerido por JPA.
    }

    public ArticleRevision(Long articleId, String title, String contentMd, Long createdBy, Instant createdAt) {
        this.articleId = articleId;
        this.title = title;
        this.contentMd = contentMd;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getArticleId() {
        return articleId;
    }

    public String getTitle() {
        return title;
    }

    public String getContentMd() {
        return contentMd;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
