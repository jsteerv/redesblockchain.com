package com.redesblockchain;

import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Autorizacion comprobada endpoint por endpoint: sin sesion nadie entra en la API, y
 * un EDITOR no llega a lo que es solo del ADMIN. Las rutas con identificador usan uno
 * que no existe: lo que se comprueba es el permiso, no el recurso.
 */
class AutorizacionApiTest extends IntegrationTest {

    private static final UsuarioAutenticado ADMIN =
            new UsuarioAutenticado(1L, "admin@pruebas.local", "Administrador", "x", List.of("ADMIN"), false);
    private static final UsuarioAutenticado EDITOR =
            new UsuarioAutenticado(2L, "editor@pruebas.local", "Editora", "x", List.of("EDITOR"), false);

    private static final String ID = "/999999";

    static Stream<Arguments> rutas() {
        return Stream.of(
                ruta(HttpMethod.GET, "/api/v1/articulos", false),
                ruta(HttpMethod.GET, "/api/v1/articulos" + ID, false),
                ruta(HttpMethod.POST, "/api/v1/articulos", false),
                ruta(HttpMethod.POST, "/api/v1/articulos/vista-previa", false),
                ruta(HttpMethod.GET, "/api/v1/panel/resumen", false),
                ruta(HttpMethod.PUT, "/api/v1/articulos" + ID, false),
                ruta(HttpMethod.POST, "/api/v1/articulos" + ID + "/publicar", false),
                ruta(HttpMethod.POST, "/api/v1/articulos" + ID + "/archivar", false),
                ruta(HttpMethod.POST, "/api/v1/articulos" + ID + "/desarchivar", false),
                ruta(HttpMethod.GET, "/api/v1/articulos" + ID + "/revisiones", false),
                ruta(HttpMethod.GET, "/api/v1/paginas", false),
                ruta(HttpMethod.GET, "/api/v1/paginas" + ID, false),
                ruta(HttpMethod.POST, "/api/v1/paginas", false),
                ruta(HttpMethod.PUT, "/api/v1/paginas" + ID, false),
                ruta(HttpMethod.POST, "/api/v1/paginas" + ID + "/publicar", false),
                ruta(HttpMethod.GET, "/api/v1/categorias", false),
                ruta(HttpMethod.POST, "/api/v1/categorias", false),
                ruta(HttpMethod.PUT, "/api/v1/categorias" + ID, false),
                ruta(HttpMethod.DELETE, "/api/v1/categorias" + ID, true),
                ruta(HttpMethod.GET, "/api/v1/etiquetas", false),
                ruta(HttpMethod.POST, "/api/v1/etiquetas", false),
                ruta(HttpMethod.PUT, "/api/v1/etiquetas" + ID, false),
                ruta(HttpMethod.DELETE, "/api/v1/etiquetas" + ID, true),
                ruta(HttpMethod.GET, "/api/v1/medios", false),
                ruta(HttpMethod.GET, "/api/v1/medios" + ID, false),
                ruta(HttpMethod.POST, "/api/v1/medios", false),
                ruta(HttpMethod.GET, "/api/v1/devlog/entradas", false),
                ruta(HttpMethod.GET, "/api/v1/devlog/entradas" + ID, false),
                ruta(HttpMethod.POST, "/api/v1/devlog/entradas", false),
                ruta(HttpMethod.PUT, "/api/v1/devlog/entradas" + ID, false),
                ruta(HttpMethod.POST, "/api/v1/devlog/entradas" + ID + "/publicar", false),
                ruta(HttpMethod.GET, "/api/v1/auth/me", false),
                ruta(HttpMethod.GET, "/api/v1/openapi", false),
                ruta(HttpMethod.GET, "/api/v1/metricas/visitas", false),
                ruta(HttpMethod.GET, "/api/v1/contactos", true),
                ruta(HttpMethod.POST, "/api/v1/contactos" + ID + "/leer", true),
                ruta(HttpMethod.POST, "/api/v1/contactos" + ID + "/archivar", true),
                ruta(HttpMethod.GET, "/api/v1/suscriptores", true),
                ruta(HttpMethod.POST, "/api/v1/suscriptores" + ID + "/baja", true),
                ruta(HttpMethod.GET, "/api/v1/usuarios", true),
                ruta(HttpMethod.POST, "/api/v1/usuarios", true),
                ruta(HttpMethod.PUT, "/api/v1/usuarios" + ID + "/password", true),
                ruta(HttpMethod.GET, "/api/v1/auditoria", true),
                ruta(HttpMethod.GET, "/api/v1/outbox", true),
                ruta(HttpMethod.GET, "/api/v1/savings/planes", true),
                ruta(HttpMethod.GET, "/api/v1/savings/planes" + ID, true),
                ruta(HttpMethod.GET, "/api/v1/savings/planes" + ID + "/movimientos", true),
                ruta(HttpMethod.GET, "/api/v1/savings/planes" + ID + "/amortizacion", true),
                ruta(HttpMethod.POST, "/api/v1/savings/depositos", true),
                ruta(HttpMethod.POST, "/api/v1/savings/prestamos", true),
                ruta(HttpMethod.POST, "/api/v1/savings/planes" + ID + "/depositos", true),
                ruta(HttpMethod.POST, "/api/v1/savings/planes" + ID + "/retiros", true),
                ruta(HttpMethod.POST, "/api/v1/savings/planes" + ID + "/intereses", true),
                ruta(HttpMethod.POST, "/api/v1/savings/planes" + ID + "/cuotas", true),
                ruta(HttpMethod.PUT, "/api/v1/savings/planes" + ID + "/colateral/precio", true),
                ruta(HttpMethod.POST, "/api/v1/savings/planes" + ID + "/liquidacion", true));
    }

    private static Arguments ruta(HttpMethod metodo, String path, boolean soloAdmin) {
        return Arguments.of(metodo, path, soloAdmin);
    }

    @ParameterizedTest(name = "{0} {1}")
    @MethodSource("rutas")
    void shouldDevolver401WhenSePideSinSesion(HttpMethod metodo, String path, boolean soloAdmin) throws Exception {
        pedir(metodo, path, null)
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @ParameterizedTest(name = "{0} {1}")
    @MethodSource("rutas")
    void shouldDevolver403WhenLaRutaEsSoloDeAdminYElUsuarioEsEditor(HttpMethod metodo, String path,
                                                                     boolean soloAdmin) throws Exception {
        if (!soloAdmin) {
            return;
        }
        pedir(metodo, path, user(EDITOR))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @ParameterizedTest(name = "{0} {1}")
    @MethodSource("rutas")
    void shouldNoRechazarPorPermisoWhenElUsuarioTieneElRol(HttpMethod metodo, String path,
                                                           boolean soloAdmin) throws Exception {
        int estado = pedir(metodo, path, user(soloAdmin ? ADMIN : EDITOR)).andReturn().getResponse().getStatus();

        assertThat(estado).isNotIn(401, 403);
    }

    @Test
    void shouldDevolver403WhenUnEditorIntentaBorrarUnaCategoria() throws Exception {
        pedir(HttpMethod.DELETE, "/api/v1/categorias" + ID, user(EDITOR))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldRedirigirAlLoginWhenSePideLaDocumentacionSinSesion() throws Exception {
        mockMvc.perform(get("/api-docs"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("http://localhost/admin/login"));
    }

    private ResultActions pedir(HttpMethod metodo, String path, RequestPostProcessor usuario) throws Exception {
        MockHttpServletRequestBuilder peticion = request(metodo, path)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON);
        if (metodo != HttpMethod.GET) {
            // El cuerpo tiene que ser valido: si no, la validacion (400) se ejecuta antes
            // que la comprobacion de permisos y no se llegaria a probar la autorizacion.
            peticion.content(path.endsWith("/password")
                    ? "{\"newPassword\": \"password-nueva-de-prueba\"}"
                    : "{}");
        }
        if (usuario != null) {
            peticion.with(usuario);
        }
        return mockMvc.perform(peticion);
    }
}
