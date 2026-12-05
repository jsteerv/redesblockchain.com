package com.redesblockchain.modules.devlog.application;

import com.redesblockchain.modules.devlog.domain.DevLogEntry;
import com.redesblockchain.modules.devlog.domain.DevLogStatus;
import com.redesblockchain.modules.devlog.infrastructure.DevLogEntryRepository;
import com.redesblockchain.shared.markdown.MarkdownRenderer;
import com.redesblockchain.shared.web.Fechas;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class DevLogService {

    /** Etiquetas en espanol de las metricas conocidas; una clave desconocida se muestra tal cual. */
    private static final Map<String, String> ETIQUETAS = Map.of(
            "tests", "tests",
            "cobertura", "cobertura",
            "commits", "commits",
            "imagenes", "imágenes",
            "articulos", "artículos");

    private final DevLogEntryRepository repository;
    private final MarkdownRenderer markdown;

    public DevLogService(DevLogEntryRepository repository, MarkdownRenderer markdown) {
        this.repository = repository;
        this.markdown = markdown;
    }

    @Transactional(readOnly = true)
    public List<DevLogEntryView> listarPublicadas() {
        return repository.findByStatusOrderByExecutedOnDescSessionCodeDesc(DevLogStatus.PUBLICADO).stream()
                .map(this::vista)
                .toList();
    }

    private DevLogEntryView vista(DevLogEntry entrada) {
        List<MetricChip> metricas = entrada.getMetrics().entrySet().stream()
                .map(e -> new MetricChip(ETIQUETAS.getOrDefault(e.getKey(), e.getKey()),
                        String.valueOf(e.getValue())))
                .toList();
        return new DevLogEntryView(entrada.getSessionCode(), Fechas.enEspanol(entrada.getExecutedOn()),
                entrada.getTitle(), entrada.getSummary(), markdown.aHtml(entrada.getStepsMd()), metricas);
    }
}
