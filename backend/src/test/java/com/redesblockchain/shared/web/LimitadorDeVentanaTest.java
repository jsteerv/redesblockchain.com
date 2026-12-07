package com.redesblockchain.shared.web;

import com.redesblockchain.RelojMutable;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class LimitadorDeVentanaTest {

    private static final String CLAVE = "203.0.113.10";
    private static final int MAXIMO = 3;
    private static final Duration VENTANA = Duration.ofMinutes(1);

    private final RelojMutable reloj = new RelojMutable(Instant.parse("2026-12-07T10:00:00Z"));
    private final LimitadorDeVentana limitador = new LimitadorDeVentana(MAXIMO, VENTANA, 10, reloj);

    @Test
    void shouldPermitirWhenNoHayEventosRegistrados() {
        assertThat(limitador.permitido(CLAVE)).isTrue();
        assertThat(limitador.esperaSegundos(CLAVE)).isZero();
    }

    @Test
    void shouldPermitirWhenLosEventosNoLleganAlMaximo() {
        for (int evento = 0; evento < MAXIMO - 1; evento++) {
            limitador.registrar(CLAVE);
        }
        assertThat(limitador.permitido(CLAVE)).isTrue();
    }

    @Test
    void shouldRechazarWhenSeAlcanzaElMaximo() {
        for (int evento = 0; evento < MAXIMO; evento++) {
            limitador.registrar(CLAVE);
        }
        assertThat(limitador.permitido(CLAVE)).isFalse();
        assertThat(limitador.esperaSegundos(CLAVE)).isEqualTo(VENTANA.toSeconds());
    }

    @Test
    void shouldVolverAPermitirWhenLosEventosSalenDeLaVentana() {
        for (int evento = 0; evento < MAXIMO; evento++) {
            limitador.registrar(CLAVE);
        }
        reloj.avanzar(VENTANA.plusSeconds(1));
        assertThat(limitador.permitido(CLAVE)).isTrue();
    }

    @Test
    void shouldNoContarLosEventosDeOtraClave() {
        for (int evento = 0; evento < MAXIMO; evento++) {
            limitador.registrar(CLAVE);
        }
        assertThat(limitador.permitido("198.51.100.7")).isTrue();
    }

    @Test
    void shouldOlvidarLaClaveWhenPasaLaVentanaYSeVuelveAIntentar() {
        limitador.registrar(CLAVE);
        reloj.avanzar(VENTANA.plusSeconds(1));
        assertThat(limitador.permitido(CLAVE)).isTrue();
        assertThat(limitador.esperaSegundos(CLAVE)).isZero();
    }

    @Test
    void shouldVolverAPermitirWhenSeLlegaAlTopeDeClaves() {
        for (int clave = 0; clave < 10; clave++) {
            for (int evento = 0; evento < MAXIMO; evento++) {
                limitador.registrar("10.0.0." + clave);
            }
        }
        // La clave numero 11 vacia la memoria: es un limite de seguridad, no de exactitud.
        limitador.registrar("10.0.0.10");
        assertThat(limitador.permitido("10.0.0.0")).isTrue();
    }
}
