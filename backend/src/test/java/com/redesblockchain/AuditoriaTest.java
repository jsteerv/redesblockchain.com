package com.redesblockchain;

import com.jayway.jsonpath.JsonPath;
import com.redesblockchain.modules.users.domain.AppUser;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Registro de auditoria: cada accion del panel deja el rastro de quien la hizo y de
 * como quedo el recurso, y solo el ADMIN puede leerlo.
 */
class AuditoriaTest extends ApiTest {

    private static final String ARTICULO = """
            {"title": "Merkle trees", "slug": "merkle-trees", "contentMd": "Cuerpo."}
            """;

    @Test
    void shouldRegistrarQuienCreaYQuienPublicaWhenUnEditorPublicaUnArticulo() throws Exception {
        AppUser editor = editor();
        MvcResult creado = mockMvc.perform(post("/api/v1/articulos").with(comoEditor()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(ARTICULO))
                .andExpect(status().isCreated())
                .andReturn();
        Long id = idDe(creado);
        mockMvc.perform(post("/api/v1/articulos/" + id + "/publicar").with(comoEditor()).with(csrf()))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/auditoria").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].action")
                    .value(hasItem("ARTICLE_PUBLISHED")))
            .andExpect(jsonPath("$.content[*].action")
                    .value(hasItem("ARTICLE_CREATED")))
            .andExpect(jsonPath("$.content[0].action").value("ARTICLE_PUBLISHED"))
            .andExpect(jsonPath("$.content[0].actorId").value(editor.getId().intValue()))
            .andExpect(jsonPath("$.content[0].entityType").value("article"))
            .andExpect(jsonPath("$.content[0].entityId").value(id.intValue()))
            .andExpect(jsonPath("$.content[0].before.status").value("BORRADOR"))
            .andExpect(jsonPath("$.content[0].after.status").value("PUBLICADO"))
            .andExpect(jsonPath("$.content[0].createdAt").isNotEmpty())
            .andExpect(jsonPath("$.content[1].action").value("ARTICLE_CREATED"))
            .andExpect(jsonPath("$.content[1].after.slug").value("merkle-trees"))
            .andExpect(jsonPath("$.content[1].before").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void shouldRegistrarElCambioDeContrasenaSinGuardarla() throws Exception {
        AppUser editor = editor();

        mockMvc.perform(put("/api/v1/usuarios/" + editor.getId() + "/password").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\": \"%s\", \"newPassword\": \"password-editor-nuevo\"}"
                        .formatted(EDITOR_PASSWORD)))
            .andExpect(status().isNoContent());

        MvcResult auditoria = mockMvc.perform(get("/api/v1/auditoria").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].action").value("USER_PASSWORD_CHANGED"))
            .andExpect(jsonPath("$.content[0].actorId").value(editor.getId().intValue()))
            .andExpect(jsonPath("$.content[0].entityType").value("app_user"))
            .andExpect(jsonPath("$.content[0].before").value(org.hamcrest.Matchers.nullValue()))
            .andExpect(jsonPath("$.content[0].after").value(org.hamcrest.Matchers.nullValue()))
            .andReturn();

        assertThat(auditoria.getResponse().getContentAsString())
                .doesNotContain(EDITOR_PASSWORD, "password-editor-nuevo", "$2a$");
    }

    @Test
    void shouldDevolver403WhenUnEditorPideLaAuditoria() throws Exception {
        mockMvc.perform(get("/api/v1/auditoria").with(comoEditor()))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }
}
