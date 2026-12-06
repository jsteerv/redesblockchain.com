package com.redesblockchain.modules.devlog.application;

import com.redesblockchain.modules.devlog.domain.DevLogEntry;
import com.redesblockchain.modules.devlog.domain.DevLogStatus;
import com.redesblockchain.modules.devlog.infrastructure.DevLogEntryRepository;
import com.redesblockchain.shared.audit.AuditService;
import com.redesblockchain.shared.markdown.MarkdownRenderer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DevLogServiceTest {

    @Mock
    private DevLogEntryRepository repository;

    @Mock
    private AuditService auditoria;

    private DevLogService servicio;

    @BeforeEach
    void setUp() {
        servicio = new DevLogService(repository, new MarkdownRenderer(), auditoria,
                Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void shouldTraducirLasEtiquetasDeLasMetricasWhenSeLista() {
        Map<String, Object> metricas = new LinkedHashMap<>();
        metricas.put("tests", 8);
        metricas.put("imagenes", 1);
        metricas.put("otra", "x");
        when(repository.findByStatusOrderByExecutedOnDescSessionCodeDesc(DevLogStatus.PUBLICADO))
                .thenReturn(List.of(entrada(metricas)));

        List<DevLogEntryView> entradas = servicio.listarPublicadas();

        assertThat(entradas).singleElement().satisfies(entrada -> {
            assertThat(entrada.sesion()).isEqualTo("S0");
            assertThat(entrada.fecha()).isEqualTo("5 de diciembre de 2026");
            assertThat(entrada.pasosHtml()).isEqualTo("<ul>\n<li>Un paso</li>\n</ul>\n");
            assertThat(entrada.metricas()).containsExactly(
                    new MetricChip("tests", "8"),
                    new MetricChip("imágenes", "1"),
                    new MetricChip("otra", "x"));
        });
    }

    @Test
    void shouldDevolverUnaListaVaciaWhenNoHayEntradasPublicadas() {
        when(repository.findByStatusOrderByExecutedOnDescSessionCodeDesc(DevLogStatus.PUBLICADO))
                .thenReturn(List.of());

        assertThat(servicio.listarPublicadas()).isEmpty();
    }

    private static DevLogEntry entrada(Map<String, Object> metricas) {
        return new DevLogEntry("S0", LocalDate.of(2026, 12, 5), "Título", "Resumen",
                "- Un paso", metricas, Instant.parse("2026-12-05T10:00:00Z"));
    }
}
