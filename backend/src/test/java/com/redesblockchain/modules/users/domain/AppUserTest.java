package com.redesblockchain.modules.users.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class AppUserTest {

    private static final Instant AHORA = Instant.parse("2026-12-05T10:00:00Z");

    private static AppUser usuario() {
        return new AppUser("Autor@Pruebas.local ", "hash", "Autor", AHORA);
    }

    @Test
    void shouldGuardarElCorreoEnMinusculasWhenSeCrea() {
        assertThat(usuario().getEmail()).isEqualTo("autor@pruebas.local");
    }

    @Test
    void shouldNoBloquearLaCuentaWhenLosFallosNoLleganAlMaximo() {
        AppUser usuario = usuario();

        for (int intento = 0; intento < PoliticaDeAcceso.MAX_INTENTOS_FALLIDOS - 1; intento++) {
            usuario.registrarFallo(AHORA);
        }

        assertThat(usuario.estaBloqueado(AHORA)).isFalse();
        assertThat(usuario.getFailedAttempts()).isEqualTo(PoliticaDeAcceso.MAX_INTENTOS_FALLIDOS - 1);
    }

    @Test
    void shouldBloquearLaCuentaWhenSeAcumulanLosFallosMaximos() {
        AppUser usuario = usuario();

        for (int intento = 0; intento < PoliticaDeAcceso.MAX_INTENTOS_FALLIDOS; intento++) {
            usuario.registrarFallo(AHORA);
        }

        assertThat(usuario.estaBloqueado(AHORA)).isTrue();
        assertThat(usuario.getLockedUntil()).isEqualTo(AHORA.plus(PoliticaDeAcceso.DURACION_BLOQUEO));
    }

    @Test
    void shouldDesbloquearLaCuentaWhenElBloqueoHaExpirado() {
        AppUser usuario = usuario();
        for (int intento = 0; intento < PoliticaDeAcceso.MAX_INTENTOS_FALLIDOS; intento++) {
            usuario.registrarFallo(AHORA);
        }
        Instant despues = AHORA.plus(PoliticaDeAcceso.DURACION_BLOQUEO).plusSeconds(1);

        assertThat(usuario.estaBloqueado(despues)).isFalse();
    }

    @Test
    void shouldVolverAEmpezarElContadorWhenElBloqueoHaExpirado() {
        AppUser usuario = usuario();
        for (int intento = 0; intento < PoliticaDeAcceso.MAX_INTENTOS_FALLIDOS; intento++) {
            usuario.registrarFallo(AHORA);
        }
        Instant despues = AHORA.plus(PoliticaDeAcceso.DURACION_BLOQUEO).plusSeconds(1);

        usuario.registrarFallo(despues);

        assertThat(usuario.getFailedAttempts()).isEqualTo(1);
        assertThat(usuario.estaBloqueado(despues)).isFalse();
    }

    @Test
    void shouldReiniciarLosFallosWhenSeIniciaSesionCorrectamente() {
        AppUser usuario = usuario();
        usuario.registrarFallo(AHORA);
        usuario.registrarFallo(AHORA);

        usuario.registrarExito(AHORA.plusSeconds(30));

        assertThat(usuario.getFailedAttempts()).isZero();
        assertThat(usuario.getLockedUntil()).isNull();
    }
}
