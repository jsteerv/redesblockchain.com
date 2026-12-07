package com.redesblockchain;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** API de las entradas del DevLog: una por sesion, en borrador hasta publicarse. */
class DevLogApiTest extends ApiTest {

    private static final String NUEVA = """
            {"sessionCode": "S99", "executedOn": "2026-12-05", "title": "Sesion de prueba",
             "summary": "Resumen de la sesion.", "stepsMd": "- Un paso\\n- Otro paso",
             "metrics": {"tests": 3}}
            """;

    @Test
    void shouldListarLasEntradasPublicadasDeEjemploWhenSePideElListado() throws Exception {
        mockMvc.perform(get("/api/v1/devlog/entradas").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(6))
            .andExpect(jsonPath("$.content[*].sessionCode").value(hasItem("S1")))
            .andExpect(jsonPath("$.content[0].sessionCode").value("S5"))
            .andExpect(jsonPath("$.content[0].status").value("PUBLICADO"));
    }

    @Test
    void shouldCrearLaEntradaEnBorradorWhenLosDatosSonValidos() throws Exception {
        mockMvc.perform(post("/api/v1/devlog/entradas").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(NUEVA))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.sessionCode").value("S99"))
            .andExpect(jsonPath("$.status").value("BORRADOR"))
            .andExpect(jsonPath("$.metrics.tests").value(3));
    }

    @Test
    void shouldDevolver409WhenLaSesionYaTieneEntrada() throws Exception {
        mockMvc.perform(post("/api/v1/devlog/entradas").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(NUEVA))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/devlog/entradas").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(NUEVA))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("SESSION_CODE_DUPLICADO"));
    }

    @Test
    void shouldDevolver400WhenElCodigoDeSesionNoTieneElFormatoEsperado() throws Exception {
        mockMvc.perform(post("/api/v1/devlog/entradas").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(NUEVA.replace("\"S99\"", "\"S99bis\"")))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[?(@.field == 'sessionCode')].message")
                    .value(hasItem("debe tener el formato S0, S1, S2...")));
    }

    @Test
    void shouldVerseEnElDevLogPublicoWhenSePublica() throws Exception {
        MvcResult creada = mockMvc.perform(post("/api/v1/devlog/entradas").with(comoEditor()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVA))
                .andExpect(status().isCreated())
                .andReturn();
        Long id = idDe(creada);

        mockMvc.perform(get("/devlog")).andExpect(content().string(org.hamcrest.Matchers.not(
                containsString("Sesion de prueba"))));

        mockMvc.perform(post("/api/v1/devlog/entradas/" + id + "/publicar").with(comoEditor()).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PUBLICADO"));

        mockMvc.perform(get("/devlog"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Sesion de prueba")))
            .andExpect(content().string(containsString("tests 3")));
    }

    @Test
    void shouldEditarLaEntradaWhenLosDatosSonValidos() throws Exception {
        MvcResult creada = mockMvc.perform(post("/api/v1/devlog/entradas").with(comoEditor()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVA))
                .andExpect(status().isCreated())
                .andReturn();
        Long id = idDe(creada);

        mockMvc.perform(put("/api/v1/devlog/entradas/" + id).with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(NUEVA.replace("Sesion de prueba", "Sesion de prueba, revisada")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Sesion de prueba, revisada"));
    }
}
