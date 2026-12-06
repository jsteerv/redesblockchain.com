package com.redesblockchain;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Flujo real del token CSRF de la SPA: la cookie que deja {@code /api/v1/auth/csrf} y la
 * cabecera con su valor. El atajo {@code with(csrf())} de otros tests sustituye el
 * repositorio de tokens del filtro para todo el contexto; esta clase usa un contexto
 * nuevo y no lo toca, que es lo unico que se parece a produccion.
 */
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
class CsrfSpaTest extends IntegrationTest {

    @Test
    void shouldAceptarElTokenDeLaCookieWhenLaSpaLoEnviaEnLaCabecera() throws Exception {
        Cookie token = tokenDeLaCookie();

        // Credenciales falsas: lo que se comprueba es que el filtro CSRF deja pasar la
        // peticion y el login responde con su propio error.
        mockMvc.perform(login(token).header("X-XSRF-TOKEN", token.getValue()))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("CREDENCIALES_INVALIDAS"));
    }

    @Test
    void shouldRechazarLaPeticionWhenLaCabeceraNoCoincideConLaCookie() throws Exception {
        Cookie token = tokenDeLaCookie();

        mockMvc.perform(login(token).header("X-XSRF-TOKEN", "otro-token"))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("CSRF_INVALID"));
    }

    @Test
    void shouldRechazarLaPeticionWhenNoSeEnviaElToken() throws Exception {
        mockMvc.perform(login(tokenDeLaCookie()))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("CSRF_INVALID"));
    }

    private static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder login(Cookie token) {
        return post("/api/v1/auth/login")
                .cookie(token)
                .param("username", "nadie@pruebas.local")
                .param("password", "incorrecta")
                .accept(MediaType.APPLICATION_JSON);
    }

    private Cookie tokenDeLaCookie() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/v1/auth/csrf")).andReturn();
        Cookie token = resultado.getResponse().getCookie("XSRF-TOKEN");
        assertThat(token).isNotNull();
        return token;
    }
}
