package com.redesblockchain.modules.content.application;

import com.redesblockchain.modules.content.domain.Article;
import com.redesblockchain.modules.content.domain.ArticleRevision;
import com.redesblockchain.modules.content.domain.ArticleStatus;
import com.redesblockchain.modules.content.infrastructure.ArticleRepository;
import com.redesblockchain.modules.content.infrastructure.ArticleRevisionRepository;
import com.redesblockchain.modules.outbox.application.OutboxService;
import com.redesblockchain.modules.outbox.domain.EventoDominio;
import com.redesblockchain.modules.taxonomy.application.TaxonomiaDto;
import com.redesblockchain.modules.taxonomy.application.TaxonomiaView;
import com.redesblockchain.modules.taxonomy.application.TaxonomyService;
import com.redesblockchain.modules.taxonomy.domain.Category;
import com.redesblockchain.modules.taxonomy.domain.Tag;
import com.redesblockchain.shared.application.Pagina;
import com.redesblockchain.shared.application.Paginacion;
import com.redesblockchain.shared.audit.AuditService;
import com.redesblockchain.shared.domain.Conflicto;
import com.redesblockchain.shared.domain.RecursoNoEncontrado;
import com.redesblockchain.shared.markdown.MarkdownRenderer;
import com.redesblockchain.shared.web.Fechas;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Casos de uso del modulo content. La transaccion vive aqui, no en el repositorio.
 * Las vistas publicas reciben DTO (ArticleCard, ArticleDetail) y el panel otros
 * (ArticuloResumen, ArticuloDetalle); nunca entidades.
 */
@Service
public class ArticleService {

    public static final int TAMANO_PAGINA = 10;
    private static final int ULTIMOS_EN_PORTADA = 6;
    private static final String ENTIDAD = "article";

    private final ArticleRepository repository;
    private final ArticleRevisionRepository revisiones;
    private final TaxonomyService taxonomia;
    private final MarkdownRenderer markdown;
    private final AuditService auditoria;
    private final OutboxService outbox;
    private final Clock clock;

    public ArticleService(ArticleRepository repository, ArticleRevisionRepository revisiones,
                          TaxonomyService taxonomia, MarkdownRenderer markdown, AuditService auditoria,
                          OutboxService outbox, Clock clock) {
        this.repository = repository;
        this.revisiones = revisiones;
        this.taxonomia = taxonomia;
        this.markdown = markdown;
        this.auditoria = auditoria;
        this.outbox = outbox;
        this.clock = clock;
    }

    // ---------- Sitio publico ----------

    @Transactional(readOnly = true)
    public Pagina<ArticleCard> listarPublicados(int pagina) {
        return Pagina.de(repository.findByStatus(ArticleStatus.PUBLICADO, paginacionPublica(pagina)),
                ArticleService::tarjeta);
    }

    @Transactional(readOnly = true)
    public Pagina<ArticleCard> listarPorCategoria(String categoriaSlug, int pagina) {
        return Pagina.de(repository.findByStatusAndCategorySlug(
                ArticleStatus.PUBLICADO, categoriaSlug, paginacionPublica(pagina)), ArticleService::tarjeta);
    }

    @Transactional(readOnly = true)
    public Pagina<ArticleCard> listarPorEtiqueta(String etiquetaSlug, int pagina) {
        return Pagina.de(repository.findByStatusAndTagSlug(
                ArticleStatus.PUBLICADO, etiquetaSlug, paginacionPublica(pagina)), ArticleService::tarjeta);
    }

    @Transactional(readOnly = true)
    public List<ArticleCard> ultimosPublicados() {
        return repository.findByStatus(ArticleStatus.PUBLICADO, PageRequest.of(0, ULTIMOS_EN_PORTADA))
                .getContent().stream().map(ArticleService::tarjeta).toList();
    }

    @Transactional(readOnly = true)
    public Optional<ArticleDetail> buscarPublicadoPorSlug(String slug) {
        return repository.findBySlugAndStatus(slug, ArticleStatus.PUBLICADO).map(this::detalle);
    }

    // ---------- Panel: consulta ----------

    /**
     * Listado del panel: articulos de cualquier estado, del editado mas recientemente
     * al mas antiguo.
     *
     * @param estado filtro opcional: BORRADOR, PUBLICADO o ARCHIVADO; null para todos
     * @param texto  filtro opcional: titulo o slug que lo contengan; null para todos
     */
    @Transactional(readOnly = true)
    public Pagina<ArticuloResumen> listar(int pagina, int tamano, String estado, String texto) {
        PageRequest paginacion = Paginacion.de(pagina, tamano);
        String busqueda = texto == null ? "" : texto.trim();
        ArticleStatus estadoFiltro = estado == null || estado.isBlank() ? null : estadoDe(estado);
        Page<Article> resultado;
        if (estadoFiltro == null) {
            resultado = busqueda.isEmpty()
                    ? repository.findAllByOrderByUpdatedAtDesc(paginacion)
                    : repository.findByTextoOrderByUpdatedAtDesc(busqueda, paginacion);
        } else {
            resultado = busqueda.isEmpty()
                    ? repository.findByStatusOrderByUpdatedAtDesc(estadoFiltro, paginacion)
                    : repository.findByStatusAndTextoOrderByUpdatedAtDesc(estadoFiltro, busqueda, paginacion);
        }
        return Pagina.de(resultado, ArticleService::resumen);
    }

    /** Cuantos articulos hay de cada estado: lo pide el dashboard. */
    @Transactional(readOnly = true)
    public ConteoArticulos contarPorEstado() {
        return new ConteoArticulos(repository.countByStatus(ArticleStatus.PUBLICADO),
                repository.countByStatus(ArticleStatus.BORRADOR),
                repository.countByStatus(ArticleStatus.ARCHIVADO));
    }

    /** HTML del Markdown con el mismo renderizador del sitio publico: lo usa la vista previa. */
    public String vistaPrevia(String texto) {
        return markdown.aHtml(texto);
    }

    @Transactional(readOnly = true)
    public ArticuloDetalle obtener(Long id) {
        return ficha(obtenerEntidad(id));
    }

    /** Historial de versiones del contenido, de la mas reciente a la mas antigua. */
    @Transactional(readOnly = true)
    public Pagina<RevisionDto> listarRevisiones(Long id, int pagina, int tamano) {
        obtenerEntidad(id);
        return Pagina.de(revisiones.findByArticleIdOrderByCreatedAtDescIdDesc(id, Paginacion.de(pagina, tamano)),
                ArticleService::revision);
    }

    // ---------- Panel: escritura ----------

    @Transactional
    public ArticuloDetalle crear(ArticuloNuevo datos, Long actorId) {
        validarSlugLibre(datos.slug());
        Article articulo = new Article(datos.title(), datos.slug(), datos.summary(), datos.contentMd(),
                clock.instant());
        articulo.asignarAutor(actorId);
        aplicarTaxonomia(articulo, datos.categoryId(), datos.tagIds());
        repository.save(articulo);
        guardarRevision(articulo, actorId);
        ArticuloDetalle creado = ficha(articulo);
        auditoria.registrar(actorId, "ARTICLE_CREATED", ENTIDAD, articulo.getId(), null, creado);
        return creado;
    }

    @Transactional
    public ArticuloDetalle editar(Long id, ArticuloEditado datos, Long actorId) {
        Article articulo = obtenerEntidad(id);
        comprobarVersion(articulo, datos.version());
        if (!articulo.getSlug().equals(datos.slug())) {
            validarSlugLibre(datos.slug());
        }
        ArticuloDetalle antes = ficha(articulo);
        articulo.editar(datos.title(), datos.slug(), datos.summary(), datos.contentMd(), clock.instant());
        aplicarTaxonomia(articulo, datos.categoryId(), datos.tagIds());
        // El flush incrementa la version: la respuesta y el rastro llevan ya la nueva.
        repository.flush();
        guardarRevision(articulo, actorId);
        ArticuloDetalle despues = ficha(articulo);
        auditoria.registrar(actorId, "ARTICLE_UPDATED", ENTIDAD, id, antes, despues);
        return despues;
    }

    @Transactional
    public ArticuloDetalle publicar(Long id, Long actorId) {
        return cambiarEstado(id, actorId, "ARTICLE_PUBLISHED", "articulo.publicado",
                articulo -> articulo.publicar(clock.instant()));
    }

    @Transactional
    public ArticuloDetalle archivar(Long id, Long actorId) {
        return cambiarEstado(id, actorId, "ARTICLE_ARCHIVED", "articulo.archivado",
                articulo -> articulo.archivar(clock.instant()));
    }

    @Transactional
    public ArticuloDetalle desarchivar(Long id, Long actorId) {
        return cambiarEstado(id, actorId, "ARTICLE_UNARCHIVED", "articulo.desarchivado",
                articulo -> articulo.desarchivar(clock.instant()));
    }

    /**
     * Cambio de estado con su rastro y su evento de dominio. Las tres cosas ocurren en la
     * misma transaccion: si algo falla, no queda ni el cambio, ni el rastro, ni el evento.
     */
    private ArticuloDetalle cambiarEstado(Long id, Long actorId, String accion, String tipoEvento,
                                          Consumer<Article> cambio) {
        Article articulo = obtenerEntidad(id);
        ArticuloDetalle antes = ficha(articulo);
        cambio.accept(articulo);
        repository.flush();
        ArticuloDetalle despues = ficha(articulo);
        auditoria.registrar(actorId, accion, ENTIDAD, id, antes, despues);
        outbox.registrar(new EventoDominio(ENTIDAD, id, tipoEvento, resumen(articulo)));
        return despues;
    }

    private void guardarRevision(Article articulo, Long actorId) {
        revisiones.save(new ArticleRevision(articulo.getId(), articulo.getTitle(), articulo.getContentMd(),
                actorId, clock.instant()));
    }

    // ---------- Reglas ----------

    private Article obtenerEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontrado(ENTIDAD, String.valueOf(id)));
    }

    private void validarSlugLibre(String slug) {
        if (repository.existsBySlug(slug)) {
            throw new Conflicto("SLUG_DUPLICADO", "Ya existe un articulo con el slug " + slug);
        }
    }

    private static void comprobarVersion(Article articulo, long version) {
        if (articulo.getVersion() != version) {
            throw new Conflicto("VERSION_DESACTUALIZADA",
                    "El articulo ha cambiado desde que lo abriste. Vuelve a cargarlo.");
        }
    }

    private void aplicarTaxonomia(Article articulo, Long categoriaId, Collection<Long> etiquetasIds) {
        articulo.asignarCategoria(categoriaId == null ? null : taxonomia.obtenerCategoria(categoriaId));
        articulo.reemplazarEtiquetas(etiquetasIds == null ? List.of() : taxonomia.obtenerEtiquetas(etiquetasIds));
    }

    private static ArticleStatus estadoDe(String estado) {
        try {
            return ArticleStatus.valueOf(estado.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Estado no valido: " + estado
                    + " (los admitidos son BORRADOR, PUBLICADO y ARCHIVADO)");
        }
    }

    // ---------- Mapeo ----------

    private static PageRequest paginacionPublica(int pagina) {
        return Paginacion.de(pagina, TAMANO_PAGINA);
    }

    private static ArticleCard tarjeta(Article article) {
        Category categoria = article.getCategory();
        return new ArticleCard(article.getTitle(), article.getSlug(), article.getSummary(),
                Fechas.enEspanol(article.getPublishedAt()),
                categoria == null ? null : categoria.getName(),
                categoria == null ? null : categoria.getSlug(),
                article.getPublishedAt());
    }

    private ArticleDetail detalle(Article article) {
        Category categoria = article.getCategory();
        List<TaxonomiaView> etiquetas = article.getTags().stream()
                .map(ArticleService::vista)
                .toList();
        return new ArticleDetail(article.getId(), article.getTitle(), article.getSlug(), article.getSummary(),
                markdown.aHtml(article.getContentMd()), Fechas.enEspanol(article.getPublishedAt()),
                categoria == null ? null : categoria.getName(),
                categoria == null ? null : categoria.getSlug(), etiquetas);
    }

    private static TaxonomiaView vista(Tag etiqueta) {
        return new TaxonomiaView(etiqueta.getName(), etiqueta.getSlug());
    }

    private static ArticuloResumen resumen(Article articulo) {
        return new ArticuloResumen(articulo.getId(), articulo.getTitle(), articulo.getSlug(),
                articulo.getSummary(), articulo.getStatus().name(), categoria(articulo), etiquetas(articulo),
                articulo.getAuthorId(), articulo.getPublishedAt(), articulo.getCreatedAt(),
                articulo.getUpdatedAt(), articulo.getVersion());
    }

    private static ArticuloDetalle ficha(Article articulo) {
        return new ArticuloDetalle(articulo.getId(), articulo.getTitle(), articulo.getSlug(),
                articulo.getSummary(), articulo.getContentMd(), articulo.getStatus().name(), categoria(articulo),
                etiquetas(articulo), articulo.getAuthorId(), articulo.getPublishedAt(),
                articulo.getCreatedAt(), articulo.getUpdatedAt(), articulo.getVersion());
    }

    private static RevisionDto revision(ArticleRevision revision) {
        return new RevisionDto(revision.getId(), revision.getArticleId(), revision.getTitle(),
                revision.getContentMd(), revision.getCreatedBy(), revision.getCreatedAt());
    }

    private static TaxonomiaDto categoria(Article articulo) {
        return articulo.getCategory() == null ? null : TaxonomiaDto.de(articulo.getCategory());
    }

    private static List<TaxonomiaDto> etiquetas(Article articulo) {
        return articulo.getTags().stream().map(TaxonomiaDto::de).toList();
    }
}
