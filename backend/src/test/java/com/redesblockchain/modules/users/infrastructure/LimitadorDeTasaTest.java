package com.redesblockchain.modules.users.infrastructure;

import com.redesblockchain.RelojMutable;
import com.redesblockchain.modules.users.domain.PoliticaDeAcceso;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class LimitadorDeTasaTest {

    private static final String IP = "203.0.113.10";
    private static final Instant AHORA = Instant.parse("2026-12-05T10:00:00Z");

    private final RelojMutable reloj = new RelojMutable(AHORA);
    private final LimitadorDeTasa limitador = new LimitadorDeTasa(reloj);

    @Test
    void shouldPermitirWhenNoHayFallosRegistrados() {
        assertThat(limitador.permitido(IP)).isTrue();
    }

    @Test
    void shouldPermitirWhenLosFallosNoLleganAlMaximo() {
        for (int fallo = 0; fallo < PoliticaDeAcceso.MAX_FALLOS_POR_IP - 1; fallo++) {
            limitador.registrarFallo(IP);
        }

        assertThat(limitador.permitido(IP)).isTrue();
    }

    @Test
    void shouldRechazarWhenSeAlcanzaElMaximoDeFallos() {
        for (int fallo = 0; fallo < PoliticaDeAcceso.MAX_FALLOS_POR_IP; fallo++) {
            limitador.registrarFallo(IP);
        }

        assertThat(limitador.permitido(IP)).isFalse();
        assertThat(limitador.esperaSegundos(IP)).isEqualTo(PoliticaDeAcceso.VENTANA_LIMITE_TASA.toSeconds());
    }

    @Test
    void shouldVolverAPermitirWhenLosFallosSalenDeLaVentana() {
        for (int fallo = 0; fallo < PoliticaDeAcceso.MAX_FALLOS_POR_IP; fallo++) {
            limitador.registrarFallo(IP);
        }

        reloj.avanzar(PoliticaDeAcceso.VENTANA_LIMITE_TASA.plusSeconds(1));

        assertThat(limitador.permitido(IP)).isTrue();
    }

    @Test
    void shouldNoContarLosFallosDeOtraIp() {
        for (int fallo = 0; fallo < PoliticaDeAcceso.MAX_FALLOS_POR_IP; fallo++) {
            limitador.registrarFallo(IP);
        }

        assertThat(limitador.permitido("198.51.100.7")).isTrue();
    }

    @Test
    void shouldOlvidarLaIpWhenPasaLaVentanaYSeVuelveAIntentar() {
        limitador.registrarFallo(IP);
        reloj.avanzar(PoliticaDeAcceso.VENTANA_LIMITE_TASA.plusSeconds(1));

        assertThat(limitador.permitido(IP)).isTrue();
        assertThat(limitador.esperaSegundos(IP)).isZero();
    }
}
