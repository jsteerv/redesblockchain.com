package com.redesblockchain.modules.media.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MediaAssetTest {

    private static final Instant AHORA = Instant.parse("2026-12-05T10:00:00Z");

    @ParameterizedTest
    @ValueSource(strings = {"image/jpeg", "image/png", "image/webp"})
    void shouldAceptarElArchivoWhenElTipoEstaPermitido(String contentType) {
        MediaAsset archivo = new MediaAsset("foto.jpg", contentType, 1024, 800, 600, "clave", AHORA);

        assertThat(archivo.getContentType()).isEqualTo(contentType);
        assertThat(archivo.getSizeBytes()).isEqualTo(1024);
        assertThat(archivo.getCreatedAt()).isEqualTo(AHORA);
    }

    @ParameterizedTest
    @ValueSource(strings = {"image/gif", "application/pdf", "text/html", "image/svg+xml"})
    void shouldRechazarElArchivoWhenElTipoNoEstaPermitido(String contentType) {
        assertThatThrownBy(() -> new MediaAsset("archivo", contentType, 1024, null, null, "clave", AHORA))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Tipo de archivo no permitido");
    }

    @Test
    void shouldRechazarElArchivoWhenSuperaElTamanoMaximo() {
        long excessive = MediaAsset.TAMANO_MAXIMO_BYTES + 1;

        assertThatThrownBy(() -> new MediaAsset("foto.png", "image/png", excessive, null, null, "clave", AHORA))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Tamano fuera de rango");
    }

    @Test
    void shouldRechazarElArchivoWhenEstaVacio() {
        assertThatThrownBy(() -> new MediaAsset("foto.png", "image/png", 0, null, null, "clave", AHORA))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
