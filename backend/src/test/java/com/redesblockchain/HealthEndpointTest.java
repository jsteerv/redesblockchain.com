package com.redesblockchain;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

/**
 * El endpoint de salud responde sin autenticacion: lo usan el health check del contenedor
 * y las sondas. El resto de Actuator exige sesion (y Caddy lo bloquea desde fuera).
 *
 * <p>Al heredar de {@link IntegrationTest}, comprueba tambien que las migraciones de
 * Flyway se aplican sobre un PostgreSQL real.
 */
class HealthEndpointTest extends IntegrationTest {

    @Test
    void shouldReturnUpWhenHealthIsRequestedWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void shouldRedirectToLoginWhenInfoIsRequestedWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/actuator/info"))
            .andExpect(status().is3xxRedirection());
    }
}
