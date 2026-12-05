package com.redesblockchain.shared.web;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class FechasTest {

    @Test
    void shouldFormatearEnEspanolWhenSePasaUnInstante() {
        assertThat(Fechas.enEspanol(Instant.parse("2026-12-05T23:30:00Z")))
                .isEqualTo("5 de diciembre de 2026");
    }

    @Test
    void shouldFormatearEnEspanolWhenSePasaUnaFecha() {
        assertThat(Fechas.enEspanol(LocalDate.of(2026, 11, 27)))
                .isEqualTo("27 de noviembre de 2026");
    }
}
