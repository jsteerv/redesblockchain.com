package com.redesblockchain.modules.content.infrastructure;

import com.redesblockchain.modules.content.domain.ArticleRevision;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArticleRevisionRepository extends JpaRepository<ArticleRevision, Long> {

    /** Historial de un articulo, de la version mas reciente a la mas antigua (idx_revision_article). */
    Page<ArticleRevision> findByArticleIdOrderByCreatedAtDescIdDesc(Long articleId, Pageable pageable);
}
