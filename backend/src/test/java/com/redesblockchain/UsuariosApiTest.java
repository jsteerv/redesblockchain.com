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

/** Gestion de usuarios: alta con roles, cambio de contrasena y permisos. */
class UsuariosApiTest extends ApiTest {

    private static final String NUEVO = """
            {"email": "nuevo@pruebas.local", "displayName": "Nuevo", "password": "password-nuevo-usuario",
             "roles": ["EDITOR"]}
            """;

    @Test
    void shouldDarDeAltaUnEditorWhenElUsuarioEsAdmin() throws Exception {
        mockMvc.perform(post("/api/v1/usuarios").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(NUEVO))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.email").value("nuevo@pruebas.local"))
            .andExpect(jsonPath("$.roles[0]").value("EDITOR"))
            .andExpect(jsonPath("$.password").doesNotExist())
            .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                .param("username", "nuevo@pruebas.local").param("password", "password-nuevo-usuario"))
            .andExpect(status().is3xxRedirection());
    }

    @Test
    void shouldDevolver403WhenUnEditorIntentaListarLosUsuarios() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios").with(comoEditor()))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void shouldDevolver409WhenElCorreoEstaRepetido() throws Exception {
        mockMvc.perform(post("/api/v1/usuarios").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(NUEVO))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/usuarios").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(NUEVO))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("EMAIL_DUPLICADO"));
    }

    @Test
    void shouldDevolver400WhenLaContrasenaEsCortaOElRolNoExiste() throws Exception {
        mockMvc.perform(post("/api/v1/usuarios").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(NUEVO.replace("password-nuevo-usuario", "corta")))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[?(@.field == 'password')].message")
                    .value(hasItem("debe tener al menos 12 caracteres")));

        mockMvc.perform(post("/api/v1/usuarios").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(NUEVO.replace("\"EDITOR\"", "\"SUPERUSUARIO\"")))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[?(@.field == 'roles')]").isNotEmpty());
    }

    @Test
    void shouldIniciarSesionConLaNuevaWhenSeCambiaLaPropiaContrasena() throws Exception {
        AppUser editor = editor();

        mockMvc.perform(put("/api/v1/usuarios/" + editor.getId() + "/password").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\": \"%s\", \"newPassword\": \"password-editor-nuevo\"}"
                        .formatted(EDITOR_PASSWORD)))
            .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                .param("username", EDITOR_EMAIL).param("password", "password-editor-nuevo"))
            .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                .param("username", EDITOR_EMAIL).param("password", EDITOR_PASSWORD))
            .andExpect(status().is3xxRedirection())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                    .redirectedUrl("/admin/login?error"));
    }

    @Test
    void shouldRechazarElCambioWhenLaContrasenaActualNoEsCorrecta() throws Exception {
        AppUser editor = editor();

        mockMvc.perform(put("/api/v1/usuarios/" + editor.getId() + "/password").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\": \"incorrecta\", \"newPassword\": \"password-editor-nuevo\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("INVALID_ARGUMENT"));
    }

    @Test
    void shouldRestablecerLaContrasenaDeOtroWhenElUsuarioEsAdmin() throws Exception {
        AppUser editor = editor();

        mockMvc.perform(put("/api/v1/usuarios/" + editor.getId() + "/password").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"newPassword\": \"password-restablecido\"}"))
            .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                .param("username", EDITOR_EMAIL).param("password", "password-restablecido"))
            .andExpect(status().is3xxRedirection());
    }

    @Test
    void shouldDevolver403WhenUnEditorIntentaCambiarLaContrasenaDeOtro() throws Exception {
        AppUser editor = editor();

        mockMvc.perform(put("/api/v1/usuarios/" + admin().getId() + "/password").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\": \"%s\", \"newPassword\": \"password-editor-nuevo\"}"
                        .formatted(EDITOR_PASSWORD)))
            .andExpect(status().isForbidden());

        assertThat(editor.getId()).isNotEqualTo(admin().getId());
    }

    @Test
    void shouldListarLosUsuariosSinElHashWhenSePideElListado() throws Exception {
        MvcResult listado = mockMvc.perform(get("/api/v1/usuarios").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].email").value(hasItem(ADMIN_EMAIL)))
            .andReturn();

        assertThat(listado.getResponse().getContentAsString()).doesNotContain("passwordHash", "$2a$");
        Number primerId = JsonPath.read(listado.getResponse().getContentAsString(), "$[0].id");
        assertThat(primerId).isNotNull();
    }
}
