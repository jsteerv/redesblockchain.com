package com.redesblockchain.modules.content.domain;

import com.redesblockchain.modules.taxonomy.domain.Category;
import com.redesblockchain.modules.taxonomy.domain.Tag;
import com.redesblockchain.shared.domain.Conflicto;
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
import org.hibernate.annotations.BatchSize;

import java.time.Instant;
import java.util.Collection;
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

    /**
     * Las etiquetas se cargan en lote: al listar una pagina de articulos, Hibernate trae
     * las de todos con una sola consulta adicional en lugar de una por articulo (N+1).
     */
    @BatchSize(size = 50)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "article_tag",
            joinColumns = @JoinColumn(name = "article_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags = new LinkedHashSet<>();

    /**
     * Usuario que creo el articulo. Es un identificador y no una relacion: el modulo de
     * contenido no necesita conocer el de usuarios para guardar quien lo escribio.
     */
    @Column(name = "author_id")
    private Long authorId;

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

    /**
     * Edita el contenido. Un articulo archivado esta congelado: para tocarlo hay que
     * desarchivarlo antes, y asi el archivo significa siempre lo mismo.
     */
    public void editar(String title, String slug, String summary, String contentMd, Instant now) {
        exigirEstado("editar", ArticleStatus.BORRADOR, ArticleStatus.PUBLICADO);
        this.title = title;
        this.slug = slug;
        this.summary = summary;
        this.contentMd = contentMd;
        this.updatedAt = now;
    }

    public void publicar(Instant now) {
        exigirEstado("publicar", ArticleStatus.BORRADOR);
        this.status = ArticleStatus.PUBLICADO;
        this.publishedAt = now;
        this.updatedAt = now;
    }

    public void archivar(Instant now) {
        exigirEstado("archivar", ArticleStatus.PUBLICADO);
        this.status = ArticleStatus.ARCHIVADO;
        this.updatedAt = now;
    }

    /** Devuelve un articulo archivado a borrador para poder editarlo y volver a publicarlo. */
    public void desarchivar(Instant now) {
        exigirEstado("desarchivar", ArticleStatus.ARCHIVADO);
        this.status = ArticleStatus.BORRADOR;
        this.publishedAt = null;
        this.updatedAt = now;
    }

    /**
     * El flujo editorial es BORRADOR -> PUBLICADO -> ARCHIVADO (y de vuelta a BORRADOR):
     * cada operacion solo se aplica desde los estados que le corresponden.
     */
    private void exigirEstado(String operacion, ArticleStatus... admitidos) {
        for (ArticleStatus admitido : admitidos) {
            if (status == admitido) {
                return;
            }
        }
        throw new Conflicto("TRANSICION_INVALIDA", "No se puede " + operacion + " un articulo en estado "
                + status + (status == ArticleStatus.ARCHIVADO ? ": desarchivalo antes." : "."));
    }

    public void asignarCategoria(Category category) {
        this.category = category;
    }

    public void reemplazarEtiquetas(Collection<Tag> nuevas) {
        this.tags.clear();
        this.tags.addAll(nuevas);
    }

    public void asignarAutor(Long authorId) {
        this.authorId = authorId;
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

    public Long getAuthorId() {
        return authorId;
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
