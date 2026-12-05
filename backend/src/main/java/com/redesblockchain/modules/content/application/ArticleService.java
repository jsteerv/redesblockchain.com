package com.redesblockchain.modules.content.application;

import com.redesblockchain.modules.content.domain.Article;
import com.redesblockchain.modules.content.domain.ArticleStatus;
import com.redesblockchain.modules.content.infrastructure.ArticleRepository;
import com.redesblockchain.modules.taxonomy.application.TaxonomiaView;
import com.redesblockchain.modules.taxonomy.domain.Category;
import com.redesblockchain.modules.taxonomy.domain.Tag;
import com.redesblockchain.shared.application.Pagina;
import com.redesblockchain.shared.domain.RecursoNoEncontrado;
import com.redesblockchain.shared.markdown.MarkdownRenderer;
import com.redesblockchain.shared.web.Fechas;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

/**
 * Casos de uso del modulo content. La transaccion vive aqui, no en el repositorio.
 * Las vistas reciben DTO (ArticleCard, ArticleDetail), nunca entidades.
 */
@Service
public class ArticleService {

    public static final int TAMANO_PAGINA = 10;
    /** Tope de elementos por pagina: evita que una peticion pida la tabla entera. */
    private static final int TAMANO_MAXIMO_PAGINA = 100;
    private static final int ULTIMOS_EN_PORTADA = 6;

    private final ArticleRepository repository;
    private final MarkdownRenderer markdown;
    private final Clock clock;

    public ArticleService(ArticleRepository repository, MarkdownRenderer markdown, Clock clock) {
        this.repository = repository;
        this.markdown = markdown;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Pagina<ArticleCard> listarPublicados(int pagina) {
        return paginaDe(repository.findByStatus(ArticleStatus.PUBLICADO, paginacion(pagina, TAMANO_PAGINA)));
    }

    @Transactional(readOnly = true)
    public Pagina<ArticleCard> listarPorCategoria(String categoriaSlug, int pagina) {
        return paginaDe(repository.findByStatusAndCategorySlug(
                ArticleStatus.PUBLICADO, categoriaSlug, paginacion(pagina, TAMANO_PAGINA)));
    }

    @Transactional(readOnly = true)
    public Pagina<ArticleCard> listarPorEtiqueta(String etiquetaSlug, int pagina) {
        return paginaDe(repository.findByStatusAndTagSlug(
                ArticleStatus.PUBLICADO, etiquetaSlug, paginacion(pagina, TAMANO_PAGINA)));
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

    @Transactional(readOnly = true)
    public Article get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontrado("articulo", String.valueOf(id)));
    }

    @Transactional
    public Article create(String title, String slug, String summary, String contentMd) {
        Article article = new Article(title, slug, summary, contentMd, clock.instant());
        return repository.save(article);
    }

    @Transactional
    public Article publish(Long id) {
        Article article = get(id);
        article.publish(clock.instant());
        return repository.save(article);
    }

    private static PageRequest paginacion(int pagina, int tamano) {
        int numero = Math.max(pagina, 0);
        return PageRequest.of(numero, Math.min(Math.max(tamano, 1), TAMANO_MAXIMO_PAGINA));
    }

    private static Pagina<ArticleCard> paginaDe(Page<Article> pagina) {
        return new Pagina<>(pagina.getContent().stream().map(ArticleService::tarjeta).toList(),
                pagina.getNumber(), pagina.getSize(), pagina.getTotalElements(), pagina.getTotalPages());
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
        return new ArticleDetail(article.getTitle(), article.getSlug(), article.getSummary(),
                markdown.aHtml(article.getContentMd()), Fechas.enEspanol(article.getPublishedAt()),
                categoria == null ? null : categoria.getName(),
                categoria == null ? null : categoria.getSlug(), etiquetas);
    }

    private static TaxonomiaView vista(Tag etiqueta) {
        return new TaxonomiaView(etiqueta.getName(), etiqueta.getSlug());
    }
}
