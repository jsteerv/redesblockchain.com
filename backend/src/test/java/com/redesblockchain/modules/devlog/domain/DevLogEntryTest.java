package com.redesblockchain.modules.devlog.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DevLogEntryTest {

    private static final Instant AHORA = Instant.parse("2026-12-05T10:00:00Z");

    @Test
    void shouldEmpezarComoBorradorWhenSeCreaUnaEntrada() {
        DevLogEntry entrada = entrada(Map.of("tests", 8));

        assertThat(entrada.getStatus()).isEqualTo(DevLogStatus.BORRADOR);
        assertThat(entrada.getExecutedOn()).isEqualTo(LocalDate.of(2026, 12, 5));
    }

    @Test
    void shouldPublicarseWhenSeAprueba() {
        DevLogEntry entrada = entrada(Map.of());

        entrada.publish(AHORA.plusSeconds(60));

        assertThat(entrada.getStatus()).isEqualTo(DevLogStatus.PUBLICADO);
    }

    @Test
    void shouldCopiarLasMetricasWhenSeCreaLaEntrada() {
        Map<String, Object> metricas = new LinkedHashMap<>();
        metricas.put("tests", 8);

        DevLogEntry entrada = entrada(metricas);
        metricas.put("tests", 99);

        assertThat(entrada.getMetrics()).containsEntry("tests", 8);
    }

    @Test
    void shouldTratarLasMetricasNulasComoVaciasWhenSeCreaLaEntrada() {
        DevLogEntry entrada = entrada(null);

        assertThat(entrada.getMetrics()).isEmpty();
    }

    private static DevLogEntry entrada(Map<String, Object> metricas) {
        return new DevLogEntry("S0", LocalDate.of(2026, 12, 5), "Título", "Resumen",
                "- Un paso", metricas, AHORA);
    }
}
