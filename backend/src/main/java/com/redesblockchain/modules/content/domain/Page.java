package com.redesblockchain.modules.content.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Pagina fija del sitio (por ejemplo, «Acerca de»). Se muestra en la ruta
 * /paginas/{slug}; «Acerca de» tiene ademas su ruta propia /acerca-de.
 */
@Entity
@Table(name = "page")
public class Page {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, unique = true, length = 220)
    private String slug;

    @Column(name = "content_md", columnDefinition = "text", nullable = false)
    private String contentMd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PageStatus status;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Page() {
        // Requerido por JPA.
    }

    public Page(String title, String slug, String contentMd, Instant now) {
        this.title = title;
        this.slug = slug;
        this.contentMd = contentMd;
        this.status = PageStatus.BORRADOR;
        this.updatedAt = now;
    }

    public void edit(String title, String slug, String contentMd, Instant now) {
        this.title = title;
        this.slug = slug;
        this.contentMd = contentMd;
        this.updatedAt = now;
    }

    public void publish(Instant now) {
        this.status = PageStatus.PUBLICADO;
        this.publishedAt = now;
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

    public String getContentMd() {
        return contentMd;
    }

    public PageStatus getStatus() {
        return status;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
