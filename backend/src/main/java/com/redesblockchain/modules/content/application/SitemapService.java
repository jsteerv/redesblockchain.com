package com.redesblockchain.modules.content.application;

import com.redesblockchain.modules.content.domain.Article;
import com.redesblockchain.modules.content.domain.ArticleStatus;
import com.redesblockchain.modules.content.domain.Page;
import com.redesblockchain.modules.content.domain.PageStatus;
import com.redesblockchain.modules.content.infrastructure.ArticleRepository;
import com.redesblockchain.modules.content.infrastructure.PageRepository;
import com.redesblockchain.modules.taxonomy.application.TaxonomiaView;
import com.redesblockchain.modules.taxonomy.application.TaxonomyService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * URLs publicas del sitio para sitemap.xml. Solo entra lo publicado: articulos,
 * paginas, categorias y etiquetas.
 */
@Service
public class SitemapService {

    /** Slug de la pagina que tiene ruta propia de primer nivel. */
    public static final String SLUG_ACERCA_DE = "acerca-de";
    /** Tope de articulos en el sitemap: el sitio es pequeno y no se pagina. */
    private static final int MAXIMO_ARTICULOS = 1000;

    private final ArticleRepository articulos;
    private final PageRepository paginas;
    private final TaxonomyService taxonomia;
    private final String baseUrl;

    public SitemapService(ArticleRepository articulos, PageRepository paginas, TaxonomyService taxonomia,
                          @Value("${app.base-url}") String baseUrl) {
        this.articulos = articulos;
        this.paginas = paginas;
        this.taxonomia = taxonomia;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @Transactional(readOnly = true)
    public List<SitemapUrl> urls() {
        List<SitemapUrl> urls = new ArrayList<>();
        urls.add(new SitemapUrl(baseUrl + "/", null));
        urls.add(new SitemapUrl(baseUrl + "/articulos", null));
        urls.add(new SitemapUrl(baseUrl + "/glosario", null));
        urls.add(new SitemapUrl(baseUrl + "/devlog", null));
        urls.add(new SitemapUrl(baseUrl + "/contacto", null));

        for (Article articulo : articulos.findByStatus(ArticleStatus.PUBLICADO,
                PageRequest.of(0, MAXIMO_ARTICULOS, Sort.by(Sort.Direction.DESC, "publishedAt"))).getContent()) {
            urls.add(new SitemapUrl(baseUrl + "/articulos/" + articulo.getSlug(), iso(articulo.getUpdatedAt())));
        }
        for (Page pagina : paginas.findByStatus(PageStatus.PUBLICADO)) {
            String ruta = SLUG_ACERCA_DE.equals(pagina.getSlug())
                    ? "/" + SLUG_ACERCA_DE
                    : "/paginas/" + pagina.getSlug();
            urls.add(new SitemapUrl(baseUrl + ruta, iso(pagina.getUpdatedAt())));
        }
        for (TaxonomiaView categoria : taxonomia.listarCategorias()) {
            urls.add(new SitemapUrl(baseUrl + "/categorias/" + categoria.slug(), null));
        }
        for (TaxonomiaView etiqueta : taxonomia.listarEtiquetas()) {
            urls.add(new SitemapUrl(baseUrl + "/etiquetas/" + etiqueta.slug(), null));
        }
        return urls;
    }

    public String baseUrl() {
        return baseUrl;
    }

    private static String iso(Instant instante) {
        return DateTimeFormatter.ISO_LOCAL_DATE.withZone(ZoneOffset.UTC).format(instante);
    }
}
