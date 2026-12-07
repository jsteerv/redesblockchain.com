package com.redesblockchain;

import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * El endpoint de salud responde sin autenticacion: lo usan el health check del contenedor
 * y las sondas. El resto de Actuator no se expone; lo que no es de salud exige sesion de
 * ADMIN (y Caddy lo bloquea desde fuera).
 *
 * <p>Al heredar de {@link IntegrationTest}, comprueba tambien que las migraciones de
 * Flyway se aplican sobre un PostgreSQL real.
 */
class HealthEndpointTest extends IntegrationTest {

    private static final UsuarioAutenticado ADMIN =
            new UsuarioAutenticado(1L, "admin@pruebas.local", "Administrador", "x", List.of("ADMIN"), false);
    private static final UsuarioAutenticado EDITOR =
            new UsuarioAutenticado(2L, "editor@pruebas.local", "Editora", "x", List.of("EDITOR"), false);

    @Test
    void shouldReturnUpWhenHealthIsRequestedWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void shouldRedirectToLoginWhenAnythingElseIsRequestedWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/actuator/metrics"))
            .andExpect(status().is3xxRedirection());
    }

    @Test
    void shouldDevolver404WhenElAdminPideUnEndpointNoExpuesto() throws Exception {
        mockMvc.perform(get("/actuator/info").with(user(ADMIN)))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldDevolver403WhenUnEditorPideLoQueNoEsDeSalud() throws Exception {
        mockMvc.perform(get("/actuator/metrics").with(user(EDITOR)))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldNoRevelarDetallesWhenSePideLaSalud() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.components").doesNotExist());
    }
}
