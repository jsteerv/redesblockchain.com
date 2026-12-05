package com.redesblockchain.modules.content.application;

import com.redesblockchain.modules.content.domain.Page;
import com.redesblockchain.modules.content.domain.PageStatus;
import com.redesblockchain.modules.content.infrastructure.PageRepository;
import com.redesblockchain.shared.markdown.MarkdownRenderer;
import com.redesblockchain.shared.web.Fechas;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PageService {

    private final PageRepository repository;
    private final MarkdownRenderer markdown;

    public PageService(PageRepository repository, MarkdownRenderer markdown) {
        this.repository = repository;
        this.markdown = markdown;
    }

    @Transactional(readOnly = true)
    public Optional<PageDetail> buscarPublicadaPorSlug(String slug) {
        return repository.findBySlugAndStatus(slug, PageStatus.PUBLICADO).map(this::detalle);
    }

    private PageDetail detalle(Page pagina) {
        return new PageDetail(pagina.getTitle(), pagina.getSlug(),
                markdown.aHtml(pagina.getContentMd()), Fechas.enEspanol(pagina.getUpdatedAt()));
    }
}
