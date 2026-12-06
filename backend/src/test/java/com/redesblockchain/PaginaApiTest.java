package com.redesblockchain;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** API de paginas fijas: una pagina creada en el panel se publica en /paginas/{slug}. */
class PaginaApiTest extends ApiTest {

    private static final String SLUG = "privacidad";
    private static final String NUEVA = """
            {"title": "Privacidad", "slug": "%s", "contentMd": "# Privacidad\\n\\nTexto."}
            """.formatted(SLUG);

    @Test
    void shouldCrearLaPaginaEnBorradorWhenLosDatosSonValidos() throws Exception {
        mockMvc.perform(post("/api/v1/paginas").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(NUEVA))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", matchesPattern("/api/v1/paginas/\\d+")))
            .andExpect(jsonPath("$.status").value("BORRADOR"))
            .andExpect(jsonPath("$.contentMd").value("# Privacidad\n\nTexto."));
    }

    @Test
    void shouldVerseEnElSitioWhenSePublica() throws Exception {
        MvcResult creada = mockMvc.perform(post("/api/v1/paginas").with(comoEditor()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVA))
                .andExpect(status().isCreated())
                .andReturn();
        Long id = idDe(creada);

        mockMvc.perform(get("/paginas/" + SLUG)).andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/paginas/" + id + "/publicar").with(comoEditor()).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PUBLICADO"));

        mockMvc.perform(get("/paginas/" + SLUG))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Privacidad")));
    }

    @Test
    void shouldEditarLaPaginaWhenLosDatosSonValidos() throws Exception {
        MvcResult creada = mockMvc.perform(post("/api/v1/paginas").with(comoEditor()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVA))
                .andExpect(status().isCreated())
                .andReturn();
        Long id = idDe(creada);

        mockMvc.perform(put("/api/v1/paginas/" + id).with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Privacidad y cookies\", \"slug\": \"privacidad\", \"contentMd\": \"Texto.\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Privacidad y cookies"));
    }

    @Test
    void shouldDevolver409WhenElSlugEstaRepetido() throws Exception {
        mockMvc.perform(post("/api/v1/paginas").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(NUEVA))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/paginas").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(NUEVA))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("SLUG_DUPLICADO"));
    }

    @Test
    void shouldListarLasPaginasDeEjemploWhenSePideElListado() throws Exception {
        mockMvc.perform(get("/api/v1/paginas").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].slug").value("acerca-de"));
    }
}
