package com.redesblockchain.modules.savings.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TasaTest {

    @Test
    void shouldCalcularElInteresSimpleWhenPasanTreintaDias() {
        Tasa tasa = new Tasa(new BigDecimal("0.085"));

        assertThat(tasa.interes(new BigDecimal("1000"), 30)).isEqualByComparingTo("6.99");
    }

    @Test
    void shouldNoDevengarInteresWhenLaTasaEsCero() {
        assertThat(new Tasa(BigDecimal.ZERO).interes(new BigDecimal("1000"), 365))
                .isEqualByComparingTo("0.00");
    }

    @Test
    void shouldCalcularLaTasaMensualWhenSePide() {
        assertThat(new Tasa(new BigDecimal("0.12")).mensual()).isEqualByComparingTo("0.01");
    }

    @Test
    void shouldQuitarLosCerosSobraantesWhenSeNormaliza() {
        assertThat(new Tasa(new BigDecimal("0.085000")).anual()).isEqualTo(new BigDecimal("0.085"));
    }

    @Test
    void shouldLanzarIllegalArgumentWhenLaTasaEsNegativa() {
        assertThatThrownBy(() -> new Tasa(new BigDecimal("-0.01")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldLanzarIllegalArgumentWhenLaTasaSuperaUno() {
        assertThatThrownBy(() -> new Tasa(new BigDecimal("1.01")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldLanzarIllegalArgumentWhenLaTasaEsNula() {
        assertThatThrownBy(() -> new Tasa(null)).isInstanceOf(IllegalArgumentException.class);
    }
}
