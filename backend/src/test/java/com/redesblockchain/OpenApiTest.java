package com.redesblockchain;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Contrato OpenAPI de la API del panel. El test lo escribe en target/openapi.json:
 * el CI lo publica como artefacto de cada build.
 */
class OpenApiTest extends ApiTest {

    @Test
    void shouldPublicarElContratoDeLaApiWhenSePideElOpenApi() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/v1/openapi").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.version").value("v1"))
            .andExpect(jsonPath("$.paths['/api/v1/articulos']").exists())
            .andExpect(jsonPath("$.paths['/api/v1/articulos/{id}/publicar']").exists())
            .andExpect(jsonPath("$.paths['/api/v1/paginas']").exists())
            .andExpect(jsonPath("$.paths['/api/v1/categorias']").exists())
            .andExpect(jsonPath("$.paths['/api/v1/etiquetas']").exists())
            .andExpect(jsonPath("$.paths['/api/v1/medios']").exists())
            .andExpect(jsonPath("$.paths['/api/v1/devlog/entradas']").exists())
            .andExpect(jsonPath("$.paths['/api/v1/usuarios']").exists())
            .andExpect(jsonPath("$.paths['/api/v1/auditoria']").exists())
            .andExpect(jsonPath("$.paths['/api/v1/auth/csrf']").exists())
            .andExpect(jsonPath("$.components.securitySchemes.sesion.type").value("apiKey"))
            .andExpect(jsonPath("$.components.securitySchemes.sesion.in").value("cookie"))
            .andExpect(jsonPath("$.paths['/articulos']").doesNotExist())
            .andExpect(jsonPath("$.paths['/admin/login']").doesNotExist())
            .andReturn();

        String contrato = resultado.getResponse().getContentAsString();
        assertThat(contrato).doesNotContain("\"actor\"", "\"principal\"", "content_md");
        Files.writeString(Path.of("target", "openapi.json"), contrato);
    }
}
