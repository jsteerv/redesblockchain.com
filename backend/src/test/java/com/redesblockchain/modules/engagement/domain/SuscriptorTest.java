package com.redesblockchain.modules.engagement.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class SuscriptorTest {

    private static final Instant AHORA = Instant.parse("2026-12-07T10:00:00Z");

    @Test
    void shouldEmpezarActivoWhenSeDaDeAlta() {
        Suscriptor suscriptor = new Suscriptor(Correo.de("Ana@Ejemplo.com"), AHORA);

        assertThat(suscriptor.getEstado()).isEqualTo(EstadoSuscriptor.ACTIVO);
        assertThat(suscriptor.getCorreo()).isEqualTo("ana@ejemplo.com");
        assertThat(suscriptor.getCreatedAt()).isEqualTo(AHORA);
    }

    @Test
    void shouldQuedarDeBajaWhenSeDaDeBaja() {
        Suscriptor suscriptor = new Suscriptor(Correo.de("ana@ejemplo.com"), AHORA);

        suscriptor.darDeBaja();

        assertThat(suscriptor.getEstado()).isEqualTo(EstadoSuscriptor.BAJA);
    }
}
