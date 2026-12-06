package com.redesblockchain;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * API de articulos: creacion, validacion, edicion con version, publicacion y
 * paginacion. El articulo creado en el panel tiene que verse en el sitio publico.
 */
class ArticuloApiTest extends ApiTest {

    private static final String SLUG = "bitcoin-y-la-prueba-de-trabajo";
    private static final String NUEVO = """
            {"title": "Bitcoin y la prueba de trabajo", "slug": "%s",
             "summary": "Cómo se secures la red.", "contentMd": "# Bitcoin\\n\\nCuerpo.",
             "categoryId": 1, "tagIds": [1, 2]}
            """.formatted(SLUG);

    @Test
    void shouldCrearUnBorradorWhenLosDatosSonValidos() throws Exception {
        mockMvc.perform(post("/api/v1/articulos").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(NUEVO))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", matchesPattern("/api/v1/articulos/\\d+")))
            .andExpect(jsonPath("$.slug").value(SLUG))
            .andExpect(jsonPath("$.status").value("BORRADOR"))
            .andExpect(jsonPath("$.version").value(0))
            .andExpect(jsonPath("$.category.slug").value("protocolos"))
            .andExpect(jsonPath("$.tags", hasSize(2)))
            .andExpect(jsonPath("$.authorId").value(editor().getId().intValue()))
            .andExpect(jsonPath("$.publishedAt").value(nullValue()));
    }

    @Test
    void shouldDevolver400ConErroresPorCampoWhenLosDatosNoSonValidos() throws Exception {
        String invalido = """
                {"title": " ", "slug": "Slug Con Mayusculas", "contentMd": "", "categoryId": -1}
                """;

        mockMvc.perform(post("/api/v1/articulos").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(invalido))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.errors[?(@.field == 'title')].message")
                    .value(hasItem("no debe estar vacío")))
            .andExpect(jsonPath("$.errors[?(@.field == 'slug')]").isNotEmpty())
            .andExpect(jsonPath("$.errors[?(@.field == 'contentMd')]").isNotEmpty())
            .andExpect(jsonPath("$.errors[?(@.field == 'categoryId')]").isNotEmpty());
    }

    @Test
    void shouldDevolver400WhenElJsonEstaMalFormado() throws Exception {
        mockMvc.perform(post("/api/v1/articulos").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\": \"sin cerrar\""))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
    }

    @Test
    void shouldDevolver415WhenElContenidoNoEsJson() throws Exception {
        mockMvc.perform(post("/api/v1/articulos").with(comoEditor()).with(csrf())
                .contentType(MediaType.TEXT_PLAIN).content(NUEVO))
            .andExpect(status().isUnsupportedMediaType())
            .andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"));
    }

    @Test
    void shouldDevolver409WhenElSlugEstaRepetido() throws Exception {
        crear();

        mockMvc.perform(post("/api/v1/articulos").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(NUEVO))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("SLUG_DUPLICADO"));
    }

    @Test
    void shouldPublicarseYVerseEnElSitioWhenSePublica() throws Exception {
        Long id = crear();

        mockMvc.perform(post("/api/v1/articulos/" + id + "/publicar").with(comoEditor()).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PUBLICADO"))
            .andExpect(jsonPath("$.version").value(1))
            .andExpect(jsonPath("$.publishedAt").isNotEmpty());

        mockMvc.perform(get("/articulos/" + SLUG))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Bitcoin y la prueba de trabajo")));
    }

    @Test
    void shouldDejarDeVerseEnElSitioWhenSeArchiva() throws Exception {
        Long id = crear();
        mockMvc.perform(post("/api/v1/articulos/" + id + "/publicar").with(comoEditor()).with(csrf()))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/articulos/" + id + "/archivar").with(comoEditor()).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ARCHIVADO"));

        mockMvc.perform(get("/articulos/" + SLUG))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldIncrementarLaVersionWhenSeEdita() throws Exception {
        Long id = crear();
        String edicion = edicion(0);

        mockMvc.perform(put("/api/v1/articulos/" + id).with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(edicion))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Bitcoin y la prueba de trabajo, revisado"))
            .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void shouldDevolver409WhenLaVersionEstaDesactualizada() throws Exception {
        Long id = crear();
        mockMvc.perform(put("/api/v1/articulos/" + id).with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(edicion(0)))
            .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/articulos/" + id).with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(edicion(0)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("VERSION_DESACTUALIZADA"));
    }

    @Test
    void shouldDevolver404WhenElArticuloNoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/articulos/999999").with(comoEditor()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void shouldDevolver404ConElFormatoDeLaApiWhenLaRutaNoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/articulos/1/inexistente").with(comoEditor()))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
            .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void shouldPaginarWhenSePidenVariasPaginas() throws Exception {
        crear();

        mockMvc.perform(get("/api/v1/articulos").param("page", "0").param("size", "2").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(2)))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(2))
            .andExpect(jsonPath("$.totalElements").value(greaterThanOrEqualTo(5)))
            .andExpect(jsonPath("$.totalPages").value(greaterThanOrEqualTo(3)));

        MvcResult primera = mockMvc.perform(get("/api/v1/articulos").param("page", "0").param("size", "2")
                .with(comoEditor())).andReturn();
        MvcResult segunda = mockMvc.perform(get("/api/v1/articulos").param("page", "1").param("size", "2")
                .with(comoEditor())).andReturn();

        Number primeraId = JsonPath.read(primera.getResponse().getContentAsString(), "$.content[0].id");
        Number segundaId = JsonPath.read(segunda.getResponse().getContentAsString(), "$.content[0].id");
        org.assertj.core.api.Assertions.assertThat(segundaId).isNotEqualTo(primeraId);
    }

    @Test
    void shouldDevolver400WhenLaPaginacionNoEsValida() throws Exception {
        mockMvc.perform(get("/api/v1/articulos").param("size", "101").with(comoEditor()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.errors[?(@.field == 'size')]").isNotEmpty());

        mockMvc.perform(get("/api/v1/articulos").param("page", "-1").with(comoEditor()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[?(@.field == 'page')]").isNotEmpty());
    }

    @Test
    void shouldFiltrarPorEstadoWhenSePideElListado() throws Exception {
        crear();

        mockMvc.perform(get("/api/v1/articulos").param("status", "BORRADOR").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].slug").value(SLUG));

        mockMvc.perform(get("/api/v1/articulos").param("status", "PUBLICADO").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(4))
            .andExpect(jsonPath("$.content[0].status").value("PUBLICADO"));

        mockMvc.perform(get("/api/v1/articulos").param("status", "INEXISTENTE").with(comoEditor()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("INVALID_ARGUMENT"));
    }

    @Test
    void shouldDevolver403WhenFaltaElTokenCsrf() throws Exception {
        mockMvc.perform(post("/api/v1/articulos").with(comoEditor())
                .contentType(MediaType.APPLICATION_JSON).content(NUEVO))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("CSRF_INVALID"));
    }

    @Test
    void shouldFiltrarPorTextoWhenSePideElListado() throws Exception {
        crear();

        mockMvc.perform(get("/api/v1/articulos").param("q", "PRUEBA").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].slug").value(SLUG));

        mockMvc.perform(get("/api/v1/articulos").param("q", "prueba").param("status", "BORRADOR")
                .with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/api/v1/articulos").param("q", "prueba").param("status", "PUBLICADO")
                .with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(0));

        mockMvc.perform(get("/api/v1/articulos").param("q", "  ").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(greaterThanOrEqualTo(5)));
    }

    @Test
    void shouldDevolverElHtmlDelSitioWhenSePideLaVistaPrevia() throws Exception {
        String markdown = """
                {"markdown": "# Titulo\\n\\n**negrita** y <script>alert(1)</script>"}
                """;

        mockMvc.perform(post("/api/v1/articulos/vista-previa").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(markdown))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.html").value(containsString("<h2>Titulo</h2>")))
            .andExpect(jsonPath("$.html").value(containsString("<strong>negrita</strong>")))
            // El HTML crudo del Markdown se escapa: lo que se ve es lo que se publicara.
            .andExpect(jsonPath("$.html").value(not(containsString("<script>"))));
    }

    @Test
    void shouldDevolver400WhenLaVistaPreviaNoTieneMarkdown() throws Exception {
        mockMvc.perform(post("/api/v1/articulos/vista-previa").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void shouldNoExponerLaEntidadWhenSeDevuelveUnArticulo() throws Exception {
        Long id = crear();

        mockMvc.perform(get("/api/v1/articulos/" + id).with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.contentMd").value("# Bitcoin\n\nCuerpo."))
            .andExpect(jsonPath("$.category.name").value("Protocolos"))
            .andExpect(jsonPath("$.tags[0].slug").value("defi"))
            .andExpect(content().string(not(org.hamcrest.Matchers.containsString("content_md"))));
    }

    @Test
    void shouldVolverABorradorWhenSeDesarchiva() throws Exception {
        Long id = crear();
        publicar(id);
        archivar(id);

        mockMvc.perform(post("/api/v1/articulos/" + id + "/desarchivar").with(comoEditor()).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("BORRADOR"))
            .andExpect(jsonPath("$.publishedAt").value(nullValue()));

        mockMvc.perform(post("/api/v1/articulos/" + id + "/publicar").with(comoEditor()).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PUBLICADO"));
    }

    @Test
    void shouldDevolver409WhenSePublicaUnArticuloArchivado() throws Exception {
        Long id = crear();
        publicar(id);
        archivar(id);

        mockMvc.perform(post("/api/v1/articulos/" + id + "/publicar").with(comoEditor()).with(csrf()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("TRANSICION_INVALIDA"));
    }

    @Test
    void shouldDevolver409WhenSeArchivaUnBorrador() throws Exception {
        Long id = crear();

        mockMvc.perform(post("/api/v1/articulos/" + id + "/archivar").with(comoEditor()).with(csrf()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("TRANSICION_INVALIDA"));
    }

    @Test
    void shouldDevolver409WhenSeEditaUnArticuloArchivado() throws Exception {
        Long id = crear();
        publicar(id);
        archivar(id);

        // La version es la correcta (crear, publicar y archivar la suben a 2): lo que
        // se comprueba es que el estado no admite la edicion.
        mockMvc.perform(put("/api/v1/articulos/" + id).with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(edicion(2)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("TRANSICION_INVALIDA"));
    }

    @Test
    void shouldGuardarUnaRevisionWhenSeCreaYCuandoSeEdita() throws Exception {
        Long id = crear();

        mockMvc.perform(get("/api/v1/articulos/" + id + "/revisiones").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].title").value("Bitcoin y la prueba de trabajo"))
            .andExpect(jsonPath("$.content[0].contentMd").value("# Bitcoin\n\nCuerpo."))
            .andExpect(jsonPath("$.content[0].createdBy").value(editor().getId().intValue()));

        mockMvc.perform(put("/api/v1/articulos/" + id).with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(edicion(0)))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/articulos/" + id + "/revisiones").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(2))
            .andExpect(jsonPath("$.content[0].title").value("Bitcoin y la prueba de trabajo, revisado"))
            .andExpect(jsonPath("$.content[0].contentMd").value("# Bitcoin\n\nCuerpo revisado."))
            .andExpect(jsonPath("$.content[1].title").value("Bitcoin y la prueba de trabajo"));
    }

    @Test
    void shouldDevolver404WhenSePidenLasRevisionesDeUnArticuloQueNoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/articulos/999999/revisiones").with(comoEditor()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    private void publicar(Long id) throws Exception {
        mockMvc.perform(post("/api/v1/articulos/" + id + "/publicar").with(comoEditor()).with(csrf()))
            .andExpect(status().isOk());
    }

    private void archivar(Long id) throws Exception {
        mockMvc.perform(post("/api/v1/articulos/" + id + "/archivar").with(comoEditor()).with(csrf()))
            .andExpect(status().isOk());
    }

    private Long crear() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/v1/articulos").with(comoEditor()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO))
                .andExpect(status().isCreated())
                .andReturn();
        return idDe(resultado);
    }

    private static String edicion(int version) {
        return """
                {"title": "Bitcoin y la prueba de trabajo, revisado", "slug": "%s",
                 "summary": "Resumen.", "contentMd": "# Bitcoin\\n\\nCuerpo revisado.",
                 "categoryId": 1, "tagIds": [1], "version": %d}
                """.formatted(SLUG, version);
    }
}
