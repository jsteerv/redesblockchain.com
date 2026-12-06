package com.redesblockchain;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Base de los tests de integracion: levanta el contexto completo contra un PostgreSQL
 * real (Testcontainers), con las migraciones de Flyway y los seeds aplicados.
 *
 * <p>El contenedor se arranca una sola vez para todas las clases que heredan de esta:
 * el contexto de Spring se reutiliza y la suite no paga el coste de arranque por clase.
 */
@SpringBootTest
@AutoConfigureMockMvc
abstract class IntegrationTest {

    /** Credenciales del ADMIN que crea el arranque de la aplicacion (AdminInicial). */
    static final String ADMIN_EMAIL = "admin@pruebas.local";
    static final String ADMIN_PASSWORD = "password-admin-de-pruebas";

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    /** Directorio temporal donde los tests de medios escriben los archivos que suben. */
    static final Path MEDIA_DIR = directorioTemporal();

    private static Path directorioTemporal() {
        try {
            return Files.createTempDirectory("rbc-media");
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        POSTGRES.start();
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.flyway.user", POSTGRES::getUsername);
        registry.add("spring.flyway.password", POSTGRES::getPassword);
        registry.add("app.admin.email", () -> ADMIN_EMAIL);
        registry.add("app.admin.password", () -> ADMIN_PASSWORD);
        // El dispatcher programado se apaga: los tests llaman al dispatcher a mano y asi
        // no hay una pasada en segundo plano que altere lo que comprueban.
        registry.add("app.outbox.programado", () -> "false");
        registry.add("app.media-dir", MEDIA_DIR::toString);
    }

    @Autowired
    protected MockMvc mockMvc;
}
