package com.redesblockchain.modules.engagement.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MensajeContactoTest {

    private static final Instant AHORA = Instant.parse("2026-12-07T10:00:00Z");
    private static final Correo CORREO = Correo.de("ana@ejemplo.com");

    @Test
    void shouldEmpezarSinLeerYSinArchivarWhenSeCrea() {
        MensajeContacto mensaje = new MensajeContacto("Ana", CORREO, "Hola", "Quiero escribirte.", AHORA);

        assertThat(mensaje.leido()).isFalse();
        assertThat(mensaje.archivado()).isFalse();
        assertThat(mensaje.getCreatedAt()).isEqualTo(AHORA);
    }

    @Test
    void shouldQuitarEspaciosWhenSeCrea() {
        MensajeContacto mensaje = new MensajeContacto("  Ana  ", CORREO, "  Hola  ", "  Quiero escribirte.  ", AHORA);

        assertThat(mensaje.getNombre()).isEqualTo("Ana");
        assertThat(mensaje.getAsunto()).isEqualTo("Hola");
        assertThat(mensaje.getCuerpo()).isEqualTo("Quiero escribirte.");
    }

    @Test
    void shouldGuardarSinAsuntoWhenNoSeIndica() {
        assertThat(new MensajeContacto("Ana", CORREO, "   ", "Quiero escribirte.", AHORA).getAsunto()).isNull();
        assertThat(new MensajeContacto("Ana", CORREO, null, "Quiero escribirte.", AHORA).getAsunto()).isNull();
    }

    @Test
    void shouldRechazarWhenElNombreOElMensajeEstanVacios() {
        assertThatThrownBy(() -> new MensajeContacto(" ", CORREO, null, "Quiero escribirte.", AHORA))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new MensajeContacto("Ana", CORREO, null, "  ", AHORA))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldConservarLaPrimeraFechaWhenSeMarcaLeidoDosVeces() {
        MensajeContacto mensaje = new MensajeContacto("Ana", CORREO, null, "Quiero escribirte.", AHORA);

        mensaje.marcarLeido(AHORA.plusSeconds(60));
        mensaje.marcarLeido(AHORA.plusSeconds(120));

        assertThat(mensaje.leido()).isTrue();
        assertThat(mensaje.getCreatedAt()).isEqualTo(AHORA);
    }

    @Test
    void shouldArchivarWhenSePide() {
        MensajeContacto mensaje = new MensajeContacto("Ana", CORREO, null, "Quiero escribirte.", AHORA);

        mensaje.archivar(AHORA);

        assertThat(mensaje.archivado()).isTrue();
        assertThat(mensaje.leido()).isFalse();
    }
}
