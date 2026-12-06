package com.redesblockchain.modules.media.domain;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class FormatoImagenTest {

    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16};
    private static final byte[] WEBP = {'R', 'I', 'F', 'F', 0x1A, 0, 0, 0, 'W', 'E', 'B', 'P'};

    @Test
    void shouldDetectarElFormatoWhenLaCabeceraEsDeUnaImagen() {
        assertThat(FormatoImagen.detectar(PNG)).contains(FormatoImagen.PNG);
        assertThat(FormatoImagen.detectar(JPEG)).contains(FormatoImagen.JPEG);
        assertThat(FormatoImagen.detectar(WEBP)).contains(FormatoImagen.WEBP);
    }

    @Test
    void shouldNoDetectarNadaWhenElContenidoNoEsUnaImagen() {
        assertThat(FormatoImagen.detectar("<html>no soy una imagen</html>".getBytes(StandardCharsets.UTF_8)))
                .isEmpty();
    }

    @Test
    void shouldNoDetectarNadaWhenElContenidoEsMuyCortoONulo() {
        assertThat(FormatoImagen.detectar(new byte[]{0x52})).isEmpty();
        assertThat(FormatoImagen.detectar(new byte[0])).isEmpty();
        assertThat(FormatoImagen.detectar(null)).isEmpty();
    }

    @Test
    void shouldNoConfundirUnContenedorRiffConWebp() {
        byte[] avi = {'R', 'I', 'F', 'F', 0x1A, 0, 0, 0, 'A', 'V', 'I', ' '};

        assertThat(FormatoImagen.detectar(avi)).isEmpty();
    }

    @Test
    void shouldDevolverElTipoYLaExtensionWhenSePide() {
        assertThat(FormatoImagen.PNG.contentType()).isEqualTo("image/png");
        assertThat(FormatoImagen.JPEG.extension()).isEqualTo("jpg");
        assertThat(FormatoImagen.WEBP.contentType()).isEqualTo("image/webp");
    }
}
