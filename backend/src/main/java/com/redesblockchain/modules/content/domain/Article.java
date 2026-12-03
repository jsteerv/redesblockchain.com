package com.redesblockchain.modules.content.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;

/**
 * Articulo del sitio. Entidad de persistencia: no se expone en la API
 * (se usan DTOs), es la regla que verifica ArchUnit.
 */
@Entity
@Table(name = "article")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, unique = true, length = 220)
    private String slug;

    @Column(length = 500)
    private String summary;

    @Column(name = "content_md", columnDefinition = "text")
    private String contentMd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ArticleStatus status;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private long version;

    protected Article() {
        // Requerido por JPA.
    }

    public Article(String title, String slug, String summary, String contentMd, Instant now) {
        this.title = title;
        this.slug = slug;
        this.summary = summary;
        this.contentMd = contentMd;
        this.status = ArticleStatus.BORRADOR;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void edit(String title, String summary, String contentMd, Instant now) {
        this.title = title;
        this.summary = summary;
        this.contentMd = contentMd;
        this.updatedAt = now;
    }

    public void publish(Instant now) {
        this.status = ArticleStatus.PUBLICADO;
        this.publishedAt = now;
        this.updatedAt = now;
    }

    public void archive(Instant now) {
        this.status = ArticleStatus.ARCHIVADO;
        this.updatedAt = now;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSlug() {
        return slug;
    }

    public String getSummary() {
        return summary;
    }

    public String getContentMd() {
        return contentMd;
    }

    public ArticleStatus getStatus() {
        return status;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long getVersion() {
        return version;
    }
}
