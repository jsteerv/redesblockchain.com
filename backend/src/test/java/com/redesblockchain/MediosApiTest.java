package com.redesblockchain;

import com.jayway.jsonpath.JsonPath;
import com.redesblockchain.modules.media.domain.AlmacenArchivos;
import com.redesblockchain.modules.media.domain.MediaAsset;
import com.redesblockchain.modules.media.infrastructure.MediaAssetRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * API de medios: consulta de metadatos, subida de imagenes y servicio publico de las
 * que se insertan en los articulos.
 */
class MediosApiTest extends ApiTest {

    /** Cabeceras minimas de cada formato: es lo que se comprueba, no el contenido completo. */
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16};
    private static final byte[] WEBP = {'R', 'I', 'F', 'F', 0x1A, 0, 0, 0, 'W', 'E', 'B', 'P'};

    private static final String CLAVE = "[0-9a-f-]{36}";

    @Autowired
    private MediaAssetRepository medios;

    @Autowired
    private AlmacenArchivos almacen;

    @Test
    void shouldListarLosMediosRegistradosWhenSePideElListado() throws Exception {
        medios.save(new MediaAsset("captura.png", "image/png", 2048, 800, 600, "abc123.png",
                Instant.parse("2026-12-05T10:00:00Z")));

        mockMvc.perform(get("/api/v1/medios").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].filename").value("captura.png"))
            .andExpect(jsonPath("$.content[0].contentType").value("image/png"))
            .andExpect(jsonPath("$.content[0].storageKey").value("abc123.png"))
            .andExpect(jsonPath("$.content[0].url").value("/img/abc123.png"));
    }

    @Test
    void shouldDevolver404WhenElMedioNoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/medios/999999").with(comoEditor()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void shouldSubirUnaImagenWhenElFormatoEsValido() throws Exception {
        MvcResult resultado = subir("carpeta/foto.png", "image/png", PNG)
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", matchesPattern("/api/v1/medios/\\d+")))
            // Se guarda solo el nombre del archivo, sin la carpeta que declara el cliente.
            .andExpect(jsonPath("$.filename").value("foto.png"))
            .andExpect(jsonPath("$.contentType").value("image/png"))
            .andExpect(jsonPath("$.sizeBytes").value(PNG.length))
            .andExpect(jsonPath("$.storageKey").value(matchesPattern(CLAVE + "\\.png")))
            .andExpect(jsonPath("$.url").value(matchesPattern("/img/" + CLAVE + "\\.png")))
            .andExpect(jsonPath("$.width").doesNotExist())
            .andReturn();

        String clave = JsonPath.read(resultado.getResponse().getContentAsString(), "$.storageKey");
        assertThat(almacen.leer(clave)).contains(PNG);

        mockMvc.perform(get("/api/v1/auditoria").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].action").value("MEDIA_UPLOADED"))
            .andExpect(jsonPath("$.content[0].actorId").value(editor().getId().intValue()))
            .andExpect(jsonPath("$.content[0].after.storageKey").value(clave));
    }

    @Test
    void shouldServirLaImagenWhenSePideSinSesion() throws Exception {
        MvcResult resultado = subir("foto.png", "image/png", PNG).andReturn();
        String url = JsonPath.read(resultado.getResponse().getContentAsString(), "$.url");

        mockMvc.perform(get(url))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.IMAGE_PNG))
            .andExpect(content().bytes(PNG))
            .andExpect(header().string("Cache-Control", containsString("immutable")))
            // El navegador no debe interpretar la imagen como otra cosa (HTML con script, por ejemplo).
            .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    void shouldGuardarElFormatoRealWhenElClienteDeclaraOtro() throws Exception {
        subir("foto.png", "image/png", WEBP)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.contentType").value("image/webp"))
            .andExpect(jsonPath("$.storageKey").value(matchesPattern(CLAVE + "\\.webp")));

        subir("foto.jpg", "image/jpeg", JPEG)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.contentType").value("image/jpeg"))
            .andExpect(jsonPath("$.storageKey").value(matchesPattern(CLAVE + "\\.jpg")));
    }

    @Test
    void shouldRechazarElArchivoWhenNoEsUnaImagen() throws Exception {
        byte[] html = "<html><script>alert(1)</script></html>".getBytes(StandardCharsets.UTF_8);

        subir("foto.png", "image/png", html)
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("INVALID_ARGUMENT"));

        assertThat(medios.count()).isZero();
    }

    @Test
    void shouldRechazarElArchivoWhenEstaVacio() throws Exception {
        subir("foto.png", "image/png", new byte[0])
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("INVALID_ARGUMENT"));
    }

    @Test
    void shouldDevolver413WhenElArchivoSuperaElLimite() throws Exception {
        byte[] enorme = new byte[(int) MediaAsset.TAMANO_MAXIMO_BYTES + 1];
        System.arraycopy(PNG, 0, enorme, 0, PNG.length);

        subir("foto.png", "image/png", enorme)
            .andExpect(status().isPayloadTooLarge())
            .andExpect(jsonPath("$.code").value("ARCHIVO_DEMASIADO_GRANDE"));
    }

    @Test
    void shouldDevolver400WhenFaltaElArchivo() throws Exception {
        mockMvc.perform(multipart("/api/v1/medios").with(comoEditor()).with(csrf()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
    }

    @Test
    void shouldDevolver403WhenFaltaElTokenCsrf() throws Exception {
        mockMvc.perform(multipart("/api/v1/medios")
                .file(new MockMultipartFile("archivo", "foto.png", "image/png", PNG))
                .with(comoEditor()))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("CSRF_INVALID"));
    }

    @Test
    void shouldDevolver401WhenSeSubeSinSesion() throws Exception {
        mockMvc.perform(multipart("/api/v1/medios")
                .file(new MockMultipartFile("archivo", "foto.png", "image/png", PNG))
                .with(csrf()))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void shouldDevolver404WhenLaImagenNoExiste() throws Exception {
        mockMvc.perform(get("/img/00000000-0000-0000-0000-000000000000.png"))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldDevolver400WhenElNombreNoEsUnaClave() throws Exception {
        mockMvc.perform(get("/img/otro.png"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    private org.springframework.test.web.servlet.ResultActions subir(String nombre, String contentType,
                                                                     byte[] contenido) throws Exception {
        return mockMvc.perform(multipart("/api/v1/medios")
                .file(new MockMultipartFile("archivo", nombre, contentType, contenido))
                .with(comoEditor()).with(csrf()));
    }
}
