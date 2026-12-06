package com.redesblockchain.modules.outbox.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OutboxEventTest {

    private static final Instant AHORA = Instant.parse("2026-12-06T10:00:00Z");
    private static final EventoDominio EVENTO =
            new EventoDominio("article", 7L, "articulo.publicado", Map.of("slug", "bitcoin"));
    private static final Map<String, Object> PAYLOAD = Map.of("slug", "bitcoin");

    private static OutboxEvent pendiente() {
        return OutboxEvent.pendiente(EVENTO, PAYLOAD, AHORA);
    }

    @Test
    void shouldNacerPendienteWhenSeRegistra() {
        OutboxEvent evento = pendiente();

        assertThat(evento.pendiente()).isTrue();
        assertThat(evento.getStatus()).isEqualTo(EstadoEvento.PENDIENTE);
        assertThat(evento.getAttempts()).isZero();
        assertThat(evento.getCreatedAt()).isEqualTo(AHORA);
        assertThat(evento.getPublishedAt()).isNull();
        assertThat(evento.getLastError()).isNull();
    }

    @Test
    void shouldMarcarComoPublicadoWhenSeEntrega() {
        OutboxEvent evento = pendiente();

        evento.marcarPublicado(AHORA.plusSeconds(5));

        assertThat(evento.pendiente()).isFalse();
        assertThat(evento.getStatus()).isEqualTo(EstadoEvento.PUBLICADO);
        assertThat(evento.getPublishedAt()).isEqualTo(AHORA.plusSeconds(5));
    }

    @Test
    void shouldSeguirPendienteWhenLosFallosNoLleganAlMaximo() {
        OutboxEvent evento = pendiente();

        evento.registrarFallo("Fallo 1", 3);
        evento.registrarFallo("Fallo 2", 3);

        assertThat(evento.getStatus()).isEqualTo(EstadoEvento.PENDIENTE);
        assertThat(evento.getAttempts()).isEqualTo(2);
        assertThat(evento.getLastError()).isEqualTo("Fallo 2");
    }

    @Test
    void shouldDescartarElEventoWhenLlegaAlMaximoDeIntentos() {
        OutboxEvent evento = pendiente();

        evento.registrarFallo("Fallo 1", 3);
        evento.registrarFallo("Fallo 2", 3);
        evento.registrarFallo("Fallo 3", 3);

        assertThat(evento.getStatus()).isEqualTo(EstadoEvento.FALLIDO);
        assertThat(evento.pendiente()).isFalse();
        assertThat(evento.getAttempts()).isEqualTo(3);
        assertThat(evento.getLastError()).isEqualTo("Fallo 3");
    }

    @Test
    void shouldReconstruirElEventoWhenSePideParaEntregarlo() {
        assertThat(pendiente().evento())
                .isEqualTo(new EventoDominio("article", 7L, "articulo.publicado", PAYLOAD));
    }

    @Test
    void shouldLanzarIllegalArgumentWhenAlEventoLeFaltaElTipo() {
        assertThatThrownBy(() -> new EventoDominio("article", 7L, " ", Map.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldLanzarIllegalArgumentWhenAlEventoLeFaltaElAgregado() {
        assertThatThrownBy(() -> new EventoDominio("article", null, "articulo.publicado", Map.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
