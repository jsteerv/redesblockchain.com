package com.redesblockchain.modules.content.infrastructure;

import com.redesblockchain.modules.content.domain.Article;
import com.redesblockchain.modules.content.domain.ArticleStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    /** Listado paginado de publicados: aprovecha el indice parcial idx_article_published. */
    List<Article> findByStatusOrderByPublishedAtDesc(ArticleStatus status, Pageable pageable);
}
