package com.redesblockchain;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Indicadores del dashboard: todos salen de la base de datos. */
class PanelApiTest extends ApiTest {

    private static final String ARTICULO = """
            {"title": "Panel", "slug": "panel-de-prueba", "contentMd": "Cuerpo."}
            """;

    @Test
    void shouldContarLosArticulosPorEstadoWhenSePideElResumen() throws Exception {
        crear();

        mockMvc.perform(get("/api/v1/panel/resumen").with(comoEditor()))
            .andExpect(status().isOk())
            // El contenido propio trae seis articulos publicados; los cuatro de ejemplo quedaron archivados.
            .andExpect(jsonPath("$.articulos.publicados").value(6))
            .andExpect(jsonPath("$.articulos.borradores").value(1))
            .andExpect(jsonPath("$.articulos.archivados").value(4))
            .andExpect(jsonPath("$.medios").value(0))
            .andExpect(jsonPath("$.outbox.pendientes").value(0))
            .andExpect(jsonPath("$.outbox.publicados").value(0))
            .andExpect(jsonPath("$.outbox.fallidos").value(0))
            .andExpect(jsonPath("$.ultimosPublicados.length()").value(6))
            .andExpect(jsonPath("$.ultimosPublicados[0].slug").isNotEmpty())
            .andExpect(jsonPath("$.ultimosPublicados[0].fecha").isNotEmpty())
            .andExpect(jsonPath("$.visitas30dias").value(0))
            .andExpect(jsonPath("$.suscriptores").value(0))
            .andExpect(jsonPath("$.mensajesSinLeer").value(0));
    }

    @Test
    void shouldSumarElEventoPendienteWhenSePublicaUnArticulo() throws Exception {
        Long id = crear();
        mockMvc.perform(post("/api/v1/articulos/" + id + "/publicar").with(comoEditor()).with(csrf()))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/panel/resumen").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.articulos.publicados").value(7))
            .andExpect(jsonPath("$.outbox.pendientes").value(1));
    }

    private Long crear() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/v1/articulos").with(comoEditor()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(ARTICULO))
                .andExpect(status().isCreated())
                .andReturn();
        return idDe(resultado);
    }
}
