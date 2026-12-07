package com.redesblockchain.modules.engagement.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorreoTest {

    @Test
    void shouldNormalizarWhenElCorreoTieneEspaciosYMayusculas() {
        assertThat(Correo.de("  Ana.Perez@Ejemplo.COM ").valor()).isEqualTo("ana.perez@ejemplo.com");
    }

    @Test
    void shouldSerElMismoCorreoWhenSoloCambiaLaCaja() {
        assertThat(Correo.de("Ana@ejemplo.com")).isEqualTo(Correo.de("ana@EJEMPLO.com"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "ana", "ana@", "@ejemplo.com", "ana@ejemplo", "ana ejemplo@x.com",
            "ana@ejemplo.c", "dos@@ejemplo.com"})
    void shouldRechazarWhenElFormatoNoEsValido(String texto) {
        assertThatThrownBy(() -> Correo.de(texto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("formato");
    }

    @Test
    void shouldRechazarWhenEsNulo() {
        assertThatThrownBy(() -> Correo.de(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRechazarWhenSuperaLaLongitudMaxima() {
        String largo = "a".repeat(Correo.LONGITUD_MAXIMA) + "@ejemplo.com";
        assertThatThrownBy(() -> Correo.de(largo)).isInstanceOf(IllegalArgumentException.class);
    }
}
