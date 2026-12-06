package com.redesblockchain.modules.devlog.application;

import com.redesblockchain.modules.devlog.domain.DevLogEntry;
import com.redesblockchain.modules.devlog.domain.DevLogStatus;
import com.redesblockchain.modules.devlog.infrastructure.DevLogEntryRepository;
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
import java.util.List;
import java.util.Map;

/** Casos de uso del DevLog: pagina publica y gestion de las entradas desde el panel. */
@Service
public class DevLogService {

    private static final String ENTIDAD = "devlog_entry";

    /** Etiquetas en espanol de las metricas conocidas; una clave desconocida se muestra tal cual. */
    private static final Map<String, String> ETIQUETAS = Map.of(
            "tests", "tests",
            "cobertura", "cobertura",
            "commits", "commits",
            "imagenes", "imágenes",
            "articulos", "artículos");

    private final DevLogEntryRepository repository;
    private final MarkdownRenderer markdown;
    private final AuditService auditoria;
    private final Clock clock;

    public DevLogService(DevLogEntryRepository repository, MarkdownRenderer markdown,
                         AuditService auditoria, Clock clock) {
        this.repository = repository;
        this.markdown = markdown;
        this.auditoria = auditoria;
        this.clock = clock;
    }

    // ---------- Sitio publico ----------

    @Transactional(readOnly = true)
    public List<DevLogEntryView> listarPublicadas() {
        return repository.findByStatusOrderByExecutedOnDescSessionCodeDesc(DevLogStatus.PUBLICADO).stream()
                .map(this::vista)
                .toList();
    }

    // ---------- Panel ----------

    @Transactional(readOnly = true)
    public Pagina<DevLogDto> listar(int pagina, int tamano) {
        return Pagina.de(repository.findAllByOrderByExecutedOnDescSessionCodeDesc(Paginacion.de(pagina, tamano)),
                DevLogService::ficha);
    }

    @Transactional(readOnly = true)
    public DevLogDto obtener(Long id) {
        return ficha(obtenerEntidad(id));
    }

    @Transactional
    public DevLogDto crear(DevLogRequest datos, Long actorId) {
        validarSesionLibre(datos.sessionCode());
        DevLogEntry entrada = repository.save(new DevLogEntry(datos.sessionCode(), datos.executedOn(),
                datos.title(), datos.summary(), datos.stepsMd(), datos.metrics(), clock.instant()));
        DevLogDto creada = ficha(entrada);
        auditoria.registrar(actorId, "DEVLOG_CREATED", ENTIDAD, entrada.getId(), null, creada);
        return creada;
    }

    @Transactional
    public DevLogDto editar(Long id, DevLogRequest datos, Long actorId) {
        DevLogEntry entrada = obtenerEntidad(id);
        if (!entrada.getSessionCode().equals(datos.sessionCode())) {
            validarSesionLibre(datos.sessionCode());
        }
        DevLogDto antes = ficha(entrada);
        entrada.edit(datos.sessionCode(), datos.executedOn(), datos.title(), datos.summary(),
                datos.stepsMd(), datos.metrics(), clock.instant());
        DevLogDto despues = ficha(entrada);
        auditoria.registrar(actorId, "DEVLOG_UPDATED", ENTIDAD, id, antes, despues);
        return despues;
    }

    @Transactional
    public DevLogDto publicar(Long id, Long actorId) {
        DevLogEntry entrada = obtenerEntidad(id);
        DevLogDto antes = ficha(entrada);
        entrada.publish(clock.instant());
        DevLogDto despues = ficha(entrada);
        auditoria.registrar(actorId, "DEVLOG_PUBLISHED", ENTIDAD, id, antes, despues);
        return despues;
    }

    private DevLogEntry obtenerEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontrado(ENTIDAD, String.valueOf(id)));
    }

    private void validarSesionLibre(String sessionCode) {
        if (repository.existsBySessionCode(sessionCode)) {
            throw new Conflicto("SESSION_CODE_DUPLICADO",
                    "Ya existe una entrada del DevLog para la sesion " + sessionCode);
        }
    }

    private DevLogEntryView vista(DevLogEntry entrada) {
        List<MetricChip> metricas = entrada.getMetrics().entrySet().stream()
                .map(e -> new MetricChip(ETIQUETAS.getOrDefault(e.getKey(), e.getKey()),
                        String.valueOf(e.getValue())))
                .toList();
        return new DevLogEntryView(entrada.getSessionCode(), Fechas.enEspanol(entrada.getExecutedOn()),
                entrada.getTitle(), entrada.getSummary(), markdown.aHtml(entrada.getStepsMd()), metricas);
    }

    private static DevLogDto ficha(DevLogEntry entrada) {
        return new DevLogDto(entrada.getId(), entrada.getSessionCode(), entrada.getExecutedOn(),
                entrada.getTitle(), entrada.getSummary(), entrada.getStepsMd(), entrada.getMetrics(),
                entrada.getStatus().name(), entrada.getCreatedAt(), entrada.getUpdatedAt());
    }
}
