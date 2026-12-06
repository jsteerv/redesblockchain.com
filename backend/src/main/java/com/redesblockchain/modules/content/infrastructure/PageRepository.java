package com.redesblockchain.modules.content.infrastructure;

import com.redesblockchain.modules.content.domain.Page;
import com.redesblockchain.modules.content.domain.PageStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PageRepository extends JpaRepository<Page, Long> {

    Optional<Page> findBySlugAndStatus(String slug, PageStatus status);

    List<Page> findByStatus(PageStatus status);

    /** Listado del panel: la pagina editada mas recientemente primero. */
    org.springframework.data.domain.Page<Page> findAllByOrderByUpdatedAtDesc(Pageable pageable);

    boolean existsBySlug(String slug);
}
