package com.redesblockchain.modules.content.application;

import com.redesblockchain.modules.content.domain.Article;
import com.redesblockchain.modules.content.domain.ArticleStatus;
import com.redesblockchain.modules.content.infrastructure.ArticleRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

/**
 * Casos de uso del modulo content. La transaccion vive aqui, no en el repositorio.
 */
@Service
public class ArticleService {

    /** Tope de elementos por pagina: evita que una peticion pida la tabla entera. */
    private static final int TAMANO_MAXIMO_PAGINA = 100;

    private final ArticleRepository repository;
    private final Clock clock;

    public ArticleService(ArticleRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Article> listPublished(int page, int size) {
        int pagina = Math.max(page, 0);
        int tamano = Math.min(Math.max(size, 1), TAMANO_MAXIMO_PAGINA);
        return repository.findByStatusOrderByPublishedAtDesc(
                ArticleStatus.PUBLICADO, PageRequest.of(pagina, tamano));
    }

    @Transactional(readOnly = true)
    public Article get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ArticleNotFound(id));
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

    /** Excepcion de dominio: se traduce a 404 en el manejador global de errores. */
    public static class ArticleNotFound extends RuntimeException {
        public ArticleNotFound(Long id) {
            super("Articulo no encontrado: " + id);
        }
    }
}
