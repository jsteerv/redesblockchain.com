package com.redesblockchain;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * El endpoint de salud responde sin autenticacion: lo usan el health check del contenedor
 * y las sondas. El resto de Actuator exige sesion (y Caddy lo bloquea desde fuera).
 *
 * Es tambien el primer test de integracion: levanta el contexto completo contra un
 * PostgreSQL real, asi que comprueba que las migraciones de Flyway se aplican.
 */
@SpringBootTest
@AutoConfigureMockMvc
class HealthEndpointTest {

    // Se arranca una vez para toda la clase; el contexto de Spring lo reutiliza.
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        POSTGRES.start();
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.flyway.user", POSTGRES::getUsername);
        registry.add("spring.flyway.password", POSTGRES::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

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
