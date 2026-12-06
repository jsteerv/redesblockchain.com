package com.redesblockchain;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.contains;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cada cambio de estado de un articulo deja un evento de dominio en el outbox, en la
 * misma transaccion que el cambio. El ADMIN puede verlos; el EDITOR no.
 */
class OutboxTest extends ApiTest {

    private static final String SLUG = "eventos-de-dominio";
    private static final String NUEVO = """
            {"title": "Eventos de dominio", "slug": "%s", "contentMd": "Cuerpo."}
            """.formatted(SLUG);

    @Test
    void shouldRegistrarElEventoWhenSePublicaUnArticulo() throws Exception {
        Long id = crear();
        mockMvc.perform(post("/api/v1/articulos/" + id + "/publicar").with(comoEditor()).with(csrf()))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/outbox").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].type").value("articulo.publicado"))
            .andExpect(jsonPath("$[0].aggregateType").value("article"))
            .andExpect(jsonPath("$[0].aggregateId").value(id.intValue()))
            .andExpect(jsonPath("$[0].status").value("PENDIENTE"))
            .andExpect(jsonPath("$[0].attempts").value(0))
            .andExpect(jsonPath("$[0].publishedAt").doesNotExist())
            .andExpect(jsonPath("$[0].payload.slug").value(SLUG))
            .andExpect(jsonPath("$[0].payload.status").value("PUBLICADO"));
    }

    @Test
    void shouldRegistrarUnEventoPorCadaCambioWhenCambiaElEstado() throws Exception {
        Long id = crear();
        mockMvc.perform(post("/api/v1/articulos/" + id + "/publicar").with(comoEditor()).with(csrf()));
        mockMvc.perform(post("/api/v1/articulos/" + id + "/archivar").with(comoEditor()).with(csrf()));
        mockMvc.perform(post("/api/v1/articulos/" + id + "/desarchivar").with(comoEditor()).with(csrf()));

        // Del mas reciente al mas antiguo.
        mockMvc.perform(get("/api/v1/outbox").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[*].type")
                    .value(contains("articulo.desarchivado", "articulo.archivado", "articulo.publicado")));
    }

    @Test
    void shouldNoRegistrarEventoWhenLaTransicionEsInvalida() throws Exception {
        Long id = crear();

        mockMvc.perform(post("/api/v1/articulos/" + id + "/archivar").with(comoEditor()).with(csrf()))
            .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/outbox").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldDevolver403WhenUnEditorPideLosEventos() throws Exception {
        mockMvc.perform(get("/api/v1/outbox").with(comoEditor()))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void shouldDevolver400WhenElLimiteNoEsValido() throws Exception {
        mockMvc.perform(get("/api/v1/outbox").param("limite", "101").with(comoAdmin()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.errors[?(@.field == 'limite')]").isNotEmpty());
    }

    private Long crear() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/v1/articulos").with(comoEditor()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO))
                .andExpect(status().isCreated())
                .andReturn();
        return idDe(resultado);
    }
}
