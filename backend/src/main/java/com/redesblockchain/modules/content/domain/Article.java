package com.redesblockchain.modules.content.domain;

import com.redesblockchain.modules.taxonomy.domain.Category;
import com.redesblockchain.modules.taxonomy.domain.Tag;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "article_tag",
            joinColumns = @JoinColumn(name = "article_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags = new LinkedHashSet<>();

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

    public void asignarCategoria(Category category) {
        this.category = category;
    }

    public void agregarEtiqueta(Tag tag) {
        this.tags.add(tag);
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

    public Category getCategory() {
        return category;
    }

    public Set<Tag> getTags() {
        return tags;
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
