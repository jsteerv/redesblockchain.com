package com.redesblockchain.modules.content.application;

import com.redesblockchain.modules.content.domain.Page;
import com.redesblockchain.modules.content.domain.PageStatus;
import com.redesblockchain.modules.content.infrastructure.PageRepository;
import com.redesblockchain.shared.application.Pagina;
import com.redesblockchain.shared.application.Paginacion;
import com.redesblockchain.shared.audit.AuditService;
import com.redesblockchain.shared.domain.Conflicto;
import com.redesblockchain.shared.domain.RecursoNoEncontrado;
import com.redesblockchain.shared.markdown.MarkdownRenderer;
import com.redesblockchain.shared.web.Fechas;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Optional;

/** Casos de uso de las paginas fijas: lectura publica y gestion desde el panel. */
@Service
public class PageService {

    private static final String ENTIDAD = "page";

    private final PageRepository repository;
    private final MarkdownRenderer markdown;
    private final AuditService auditoria;
    private final Clock clock;

    public PageService(PageRepository repository, MarkdownRenderer markdown, AuditService auditoria, Clock clock) {
        this.repository = repository;
        this.markdown = markdown;
        this.auditoria = auditoria;
        this.clock = clock;
    }

    // ---------- Sitio publico ----------

    @Transactional(readOnly = true)
    public Optional<PageDetail> buscarPublicadaPorSlug(String slug) {
        return repository.findBySlugAndStatus(slug, PageStatus.PUBLICADO).map(this::detalle);
    }

    // ---------- Panel ----------

    @Transactional(readOnly = true)
    public Pagina<PaginaDto> listar(int pagina, int tamano) {
        return Pagina.de(repository.findAllByOrderByUpdatedAtDesc(Paginacion.de(pagina, tamano)),
                PageService::ficha);
    }

    @Transactional(readOnly = true)
    public PaginaDto obtener(Long id) {
        return ficha(obtenerEntidad(id));
    }

    @Transactional
    public PaginaDto crear(PaginaRequest datos, Long actorId) {
        validarSlugLibre(datos.slug());
        Page pagina = repository.save(new Page(datos.title(), datos.slug(), datos.contentMd(), clock.instant()));
        PaginaDto creada = ficha(pagina);
        auditoria.registrar(actorId, "PAGE_CREATED", ENTIDAD, pagina.getId(), null, creada);
        return creada;
    }

    @Transactional
    public PaginaDto editar(Long id, PaginaRequest datos, Long actorId) {
        Page pagina = obtenerEntidad(id);
        if (!pagina.getSlug().equals(datos.slug())) {
            validarSlugLibre(datos.slug());
        }
        PaginaDto antes = ficha(pagina);
        pagina.edit(datos.title(), datos.slug(), datos.contentMd(), clock.instant());
        PaginaDto despues = ficha(pagina);
        auditoria.registrar(actorId, "PAGE_UPDATED", ENTIDAD, id, antes, despues);
        return despues;
    }

    @Transactional
    public PaginaDto publicar(Long id, Long actorId) {
        Page pagina = obtenerEntidad(id);
        PaginaDto antes = ficha(pagina);
        pagina.publish(clock.instant());
        PaginaDto despues = ficha(pagina);
        auditoria.registrar(actorId, "PAGE_PUBLISHED", ENTIDAD, id, antes, despues);
        return despues;
    }

    private Page obtenerEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontrado(ENTIDAD, String.valueOf(id)));
    }

    private void validarSlugLibre(String slug) {
        if (repository.existsBySlug(slug)) {
            throw new Conflicto("SLUG_DUPLICADO", "Ya existe una pagina con el slug " + slug);
        }
    }

    private PageDetail detalle(Page pagina) {
        return new PageDetail(pagina.getTitle(), pagina.getSlug(),
                markdown.aHtml(pagina.getContentMd()), Fechas.enEspanol(pagina.getUpdatedAt()));
    }

    private static PaginaDto ficha(Page pagina) {
        return new PaginaDto(pagina.getId(), pagina.getTitle(), pagina.getSlug(), pagina.getContentMd(),
                pagina.getStatus().name(), pagina.getPublishedAt(), pagina.getUpdatedAt());
    }
}
