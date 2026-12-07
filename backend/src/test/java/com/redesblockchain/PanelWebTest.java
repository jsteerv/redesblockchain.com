package com.redesblockchain;

import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Rutas del panel: cada una reenvia al index.html de la SPA, que es quien enruta en el
 * cliente. MockMvc no ejecuta el reenvio, asi que se comprueba el destino y, aparte,
 * que el destino existe: en los tests, el index.html es un marcador de la carpeta de
 * recursos de prueba (el de verdad lo compila Vite dentro de la imagen).
 */
class PanelWebTest extends IntegrationTest {

    @ParameterizedTest
    @ValueSource(strings = {"/admin", "/admin/", "/admin/articulos", "/admin/articulos/nuevo",
            "/admin/articulos/5", "/admin/medios", "/admin/comunidad"})
    void shouldServirLaSpaWhenSePideUnaRutaDelPanelConSesion(String ruta) throws Exception {
        mockMvc.perform(get(ruta).with(conSesion()))
            .andExpect(status().isOk())
            .andExpect(forwardedUrl("/admin/index.html"));
    }

    @Test
    void shouldServirLaSpaWhenSePideElLoginSinSesion() throws Exception {
        mockMvc.perform(get("/admin/login"))
            .andExpect(status().isOk())
            .andExpect(forwardedUrl("/admin/index.html"));
    }

    /** El reenvio de /admin/login a /admin/index.html pasa por el filtro: tiene que ser público. */
    @Test
    void shouldServirElIndexDeLaSpaWhenSePideSinSesion() throws Exception {
        mockMvc.perform(get("/admin/index.html"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("panel-de-prueba")));
    }

    @Test
    void shouldRedirigirAlLoginWhenSePideUnaRutaDelPanelSinSesion() throws Exception {
        mockMvc.perform(get("/admin/articulos"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("http://localhost/admin/login"));
    }

    @Test
    void shouldDevolver404WhenLaRutaDelPanelNoExiste() throws Exception {
        mockMvc.perform(get("/admin/inexistente").with(conSesion()))
            .andExpect(status().isNotFound());
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor conSesion() {
        return user(new UsuarioAutenticado(1L, "panel@pruebas.local", "Panel", "x", List.of("ADMIN"), false));
    }
}
