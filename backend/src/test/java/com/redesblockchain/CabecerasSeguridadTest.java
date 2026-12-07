package com.redesblockchain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cabeceras de seguridad que pone la aplicacion en todas las respuestas: el sitio
 * publico, el panel y los medios. Las que añade el proxy (HSTS, Referrer-Policy) se
 * comprueban al desplegar.
 */
class CabecerasSeguridadTest extends IntegrationTest {

    @ParameterizedTest
    @ValueSource(strings = {"/", "/articulos", "/contacto", "/admin/index.html", "/actuator/health"})
    void shouldEnviarLasCabecerasDeSeguridadWhenSePideCualquierPagina(String ruta) throws Exception {
        mockMvc.perform(get(ruta))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Content-Type-Options", "nosniff"))
            .andExpect(header().string("X-Frame-Options", "DENY"))
            .andExpect(header().string("Permissions-Policy",
                    "camera=(), microphone=(), geolocation=(), payment=()"))
            .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")))
            .andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")))
            .andExpect(header().string("Content-Security-Policy", containsString("form-action 'self'")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/articulos", "/contacto", "/admin/index.html"})
    void shouldNoPermitirEstilosNiScriptsEnLineaWhenSePideUnaPagina(String ruta) throws Exception {
        // La politica no cede a 'unsafe-inline': las plantillas y la SPA no lo necesitan.
        mockMvc.perform(get(ruta))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Security-Policy", not(containsString("unsafe-inline"))))
            .andExpect(header().string("Content-Security-Policy", not(containsString("unsafe-eval"))));
    }

    @Test
    void shouldNoEnviarLaVersionDelServidorWhenSePideUnaPagina() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(header().doesNotExist("X-Powered-By"));
    }
}
