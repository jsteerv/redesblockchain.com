package com.redesblockchain;

import com.redesblockchain.modules.users.domain.AppUser;
import com.redesblockchain.modules.users.domain.PoliticaDeAcceso;
import com.redesblockchain.modules.users.domain.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Inicio y cierre de sesion con el formulario del panel: credenciales, bloqueo
 * temporal, limite de tasa por IP, CSRF y rotacion del identificador de sesion.
 */
class AutenticacionTest extends ApiTest {

    private static final String PASSWORD = "password-de-prueba-123";
    private static final AtomicInteger CONTADOR_IP = new AtomicInteger(1);

    @Autowired
    private ApplicationContext contexto;

    private String email;
    private String ip;

    @BeforeEach
    void setUp() {
        email = "usuario-" + UUID.randomUUID() + "@pruebas.local";
        usuarios.crear(email, "Usuario", PASSWORD, Set.of(Role.EDITOR), null);
        int numero = CONTADOR_IP.getAndIncrement();
        ip = "10." + (numero / 250) + "." + (numero % 250 + 1);
    }

    @Test
    void shouldIniciarSesionYConsultarElUsuarioWhenLasCredencialesSonCorrectas() throws Exception {
        MockHttpSession sesion = new MockHttpSession();

        mockMvc.perform(login(email, PASSWORD).session(sesion))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin"));

        mockMvc.perform(get("/api/v1/auth/me").session(sesion))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value(email))
            .andExpect(jsonPath("$.roles[0]").value("EDITOR"))
            .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void shouldRedirigirConErrorWhenLaContrasenaEsIncorrecta() throws Exception {
        mockMvc.perform(login(email, "incorrecta"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/login?error"));
    }

    @Test
    void shouldRedirigirConErrorWhenElCorreoNoExiste() throws Exception {
        mockMvc.perform(login("nadie@pruebas.local", PASSWORD))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/login?error"));
    }

    @Test
    void shouldBloquearLaCuentaWhenSeAcumulanLosIntentosFallidos() throws Exception {
        for (int intento = 0; intento < PoliticaDeAcceso.MAX_INTENTOS_FALLIDOS; intento++) {
            mockMvc.perform(login(email, "incorrecta"))
                .andExpect(redirectedUrl("/admin/login?error"));
        }

        mockMvc.perform(login(email, PASSWORD))
            .andExpect(redirectedUrl("/admin/login?bloqueado"));

        assertThat(usuario(email).getLockedUntil()).isNotNull();
    }

    @Test
    void shouldReiniciarElContadorDeFallosWhenSeIniciaSesionCorrectamente() throws Exception {
        mockMvc.perform(login(email, "incorrecta")).andExpect(redirectedUrl("/admin/login?error"));
        mockMvc.perform(login(email, "incorrecta")).andExpect(redirectedUrl("/admin/login?error"));
        assertThat(usuario(email).getFailedAttempts()).isEqualTo(2);

        mockMvc.perform(login(email, PASSWORD)).andExpect(redirectedUrl("/admin"));

        assertThat(usuario(email).getFailedAttempts()).isZero();
    }

    @Test
    void shouldDevolver429WhenLaIpSuperaElLimiteDeIntentos() throws Exception {
        for (int intento = 0; intento < PoliticaDeAcceso.MAX_FALLOS_POR_IP; intento++) {
            mockMvc.perform(login("desconocido-" + intento + "@pruebas.local", "incorrecta"))
                .andExpect(redirectedUrl("/admin/login?error"));
        }

        mockMvc.perform(login(email, PASSWORD))
            .andExpect(status().isTooManyRequests())
            .andExpect(header().exists("Retry-After"))
            .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
            .andExpect(jsonPath("$.code").value("RATE_LIMITED"))
            .andExpect(jsonPath("$.status").value(429));
    }

    @Test
    void shouldCerrarLaSesionWhenSeHaceLogout() throws Exception {
        MockHttpSession sesion = new MockHttpSession();
        mockMvc.perform(login(email, PASSWORD).session(sesion)).andExpect(redirectedUrl("/admin"));

        mockMvc.perform(post("/api/v1/auth/logout").session(sesion).with(csrf()).with(desdeLaIp()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/login?logout"));

        assertThat(sesion.isInvalid()).isTrue();
        mockMvc.perform(get("/api/v1/auth/me"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRechazarElLoginWhenFaltaElTokenCsrf() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                .param("username", email).param("password", PASSWORD).with(desdeLaIp()))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("CSRF_INVALID"));
    }

    @Test
    void shouldRotarElIdentificadorDeSesionWhenSeIniciaSesion() throws Exception {
        MockHttpSession sesion = new MockHttpSession();
        String identificadorInicial = sesion.getId();

        mockMvc.perform(login(email, PASSWORD).session(sesion))
            .andExpect(redirectedUrl("/admin"));

        assertThat(sesion.getId()).isNotEqualTo(identificadorInicial);
    }

    @Test
    void shouldServirLaSpaWhenSePideLaPaginaDeLogin() throws Exception {
        mockMvc.perform(get("/admin/login"))
            .andExpect(status().isOk())
            .andExpect(forwardedUrl("/admin/index.html"));
    }

    @Test
    void shouldRedirigirAlLoginWhenSePideElPanelSinSesion() throws Exception {
        mockMvc.perform(get("/admin"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("http://localhost/admin/login"));
    }

    @Test
    void shouldServirLaSpaWhenHaySesion() throws Exception {
        mockMvc.perform(get("/admin").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(forwardedUrl("/admin/index.html"))
            .andExpect(content().string(not(containsString(PASSWORD))));
    }

    @Test
    void shouldIniciarSesionWhenLaSpaEnviaCredencialesCorrectas() throws Exception {
        MockHttpSession sesion = new MockHttpSession();

        mockMvc.perform(login(email, PASSWORD).accept(MediaType.APPLICATION_JSON).session(sesion))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin"));

        mockMvc.perform(get("/api/v1/auth/me").session(sesion))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    void shouldDevolver401ConProblemDetailWhenLaSpaEnviaCredencialesIncorrectas() throws Exception {
        mockMvc.perform(login(email, "incorrecta").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized())
            .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
            .andExpect(jsonPath("$.code").value("CREDENCIALES_INVALIDAS"));
    }

    @Test
    void shouldDevolver423ConProblemDetailWhenLaSpaEnviaUnaCuentaBloqueada() throws Exception {
        for (int intento = 0; intento < PoliticaDeAcceso.MAX_INTENTOS_FALLIDOS; intento++) {
            mockMvc.perform(login(email, "incorrecta"))
                .andExpect(redirectedUrl("/admin/login?error"));
        }

        mockMvc.perform(login(email, PASSWORD).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isLocked())
            .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
            .andExpect(jsonPath("$.code").value("CUENTA_BLOQUEADA"));
    }

    @Test
    void shouldDevolverElTokenCsrfWhenSePideSinSesion() throws Exception {
        mockMvc.perform(get("/api/v1/auth/csrf"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.headerName").isNotEmpty())
            .andExpect(jsonPath("$.parameterName").value("_csrf"))
            .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void shouldNoCrearElUsuarioPorDefectoDeSpringBoot() {
        assertThat(contexto.getBeansOfType(InMemoryUserDetailsManager.class)).isEmpty();
    }

    private AppUser usuario(String correo) {
        return repositorioUsuarios.findByEmail(correo).orElseThrow();
    }

    private MockHttpServletRequestBuilder login(String correo, String password) {
        return post("/api/v1/auth/login")
                .param("username", correo)
                .param("password", password)
                .with(csrf())
                .with(desdeLaIp());
    }

    /** Cada test usa una IP distinta para no compartir el limite de tasa en memoria. */
    private RequestPostProcessor desdeLaIp() {
        return peticion -> {
            peticion.setRemoteAddr(ip);
            return peticion;
        };
    }
}
