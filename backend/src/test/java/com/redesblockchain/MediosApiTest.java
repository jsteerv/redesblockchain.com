package com.redesblockchain;

import com.redesblockchain.modules.media.domain.MediaAsset;
import com.redesblockchain.modules.media.infrastructure.MediaAssetRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.time.Instant;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** API de medios: en S2 solo se consultan los metadatos; la subida llega con la SPA. */
class MediosApiTest extends ApiTest {

    @Autowired
    private MediaAssetRepository medios;

    @Test
    void shouldListarLosMediosRegistradosWhenSePideElListado() throws Exception {
        medios.save(new MediaAsset("captura.png", "image/png", 2048, 800, 600, "abc123.png",
                Instant.parse("2026-12-05T10:00:00Z")));

        mockMvc.perform(get("/api/v1/medios").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].filename").value("captura.png"))
            .andExpect(jsonPath("$.content[0].contentType").value("image/png"))
            .andExpect(jsonPath("$.content[0].storageKey").value("abc123.png"));
    }

    @Test
    void shouldDevolver404WhenElMedioNoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/medios/999999").with(comoEditor()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void shouldDevolver405WhenSeIntentaSubirUnMedio() throws Exception {
        mockMvc.perform(post("/api/v1/medios").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isMethodNotAllowed())
            .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
    }
}
