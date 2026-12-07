package com.redesblockchain;

import com.redesblockchain.modules.engagement.domain.EstadoSuscriptor;
import com.redesblockchain.modules.engagement.domain.PoliticaDeEnvio;
import com.redesblockchain.modules.engagement.domain.Suscriptor;
import com.redesblockchain.modules.engagement.infrastructure.MensajeContactoRepository;
import com.redesblockchain.modules.engagement.infrastructure.SuscriptorRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Formularios publicos de contacto y newsletter: el recorrido completo, con el token
 * CSRF que renderiza la pagina y la cookie que deja la respuesta.
 *
 * <p>El atajo {@code with(csrf())} de otros tests sustituye el repositorio de tokens del
 * filtro por uno de sesion para todo el contexto. Esta clase necesita el real (la cookie),
 * asi que arranca con un contexto nuevo, como {@link CsrfSpaTest}.
 */
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
class FormulariosPublicosTest extends IntegrationTest {

    private static final String CONTACTO = "/contacto";
    private static final String NEWSLETTER = "/newsletter";
    private static final Pattern TOKEN = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");

    @Autowired
    private MensajeContactoRepository mensajes;

    @Autowired
    private SuscriptorRepository suscriptores;

    @BeforeEach
    void limpiar() {
        mensajes.deleteAll();
        suscriptores.deleteAll();
    }

    @Test
    void shouldMostrarLosDosFormulariosWhenSePideLaPaginaDeContacto() throws Exception {
        mockMvc.perform(get(CONTACTO))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("<h1>Contacto</h1>")))
            .andExpect(content().string(containsString("action=\"/contacto\"")))
            .andExpect(content().string(containsString("action=\"/newsletter\"")))
            .andExpect(content().string(containsString("name=\"_csrf\"")))
            .andExpect(content().string(containsString("href=\"/contacto\">Contacto</a>")));
    }

    @Test
    void shouldGuardarElMensajeWhenSeEnviaElFormulario() throws Exception {
        Formulario formulario = abrirFormulario();

        enviar(formulario, CONTACTO, "203.0.113.1",
                "nombre", "  Ana Pérez  ", "correo", "Ana@Ejemplo.com", "asunto", "  Hola  ",
                "cuerpo", "  Quiero escribirte sobre el sitio.  ", "sitioWeb", "")
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/contacto?enviado=1"));

        assertThat(mensajes.findAll()).singleElement().satisfies(mensaje -> {
            assertThat(mensaje.getNombre()).isEqualTo("Ana Pérez");
            assertThat(mensaje.getCorreo()).isEqualTo("ana@ejemplo.com");
            assertThat(mensaje.getAsunto()).isEqualTo("Hola");
            assertThat(mensaje.getCuerpo()).isEqualTo("Quiero escribirte sobre el sitio.");
            assertThat(mensaje.leido()).isFalse();
            assertThat(mensaje.archivado()).isFalse();
        });
    }

    @Test
    void shouldConfirmarElEnvioWhenSeRecargaLaPagina() throws Exception {
        mockMvc.perform(get(CONTACTO).param("enviado", "1"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Tu mensaje se ha guardado")));
    }

    @Test
    void shouldRechazarSinGuardarWhenSeEnviaSinTokenCsrf() throws Exception {
        mockMvc.perform(post(CONTACTO).with(desde("203.0.113.2"))
                        .param("nombre", "Ana").param("correo", "ana@ejemplo.com")
                        .param("cuerpo", "Quiero escribirte sobre el sitio."))
            .andExpect(status().isForbidden());

        assertThat(mensajes.findAll()).isEmpty();
    }

    @Test
    void shouldDevolver400YConservarLosDatosWhenElCorreoNoEsValido() throws Exception {
        Formulario formulario = abrirFormulario();

        enviar(formulario, CONTACTO, "203.0.113.3",
                "nombre", "Ana", "correo", "ana@", "asunto", "Hola",
                "cuerpo", "Quiero escribirte sobre el sitio.", "sitioWeb", "")
            .andExpect(status().isBadRequest())
            .andExpect(content().string(containsString("indica un correo electrónico válido")))
            .andExpect(content().string(containsString("value=\"Ana\"")))
            .andExpect(content().string(containsString("aria-invalid=\"true\"")));

        assertThat(mensajes.findAll()).isEmpty();
    }

    @Test
    void shouldNoRellenarElCorreoDeLaNewsletterWhenFallaElEnvioDelMensaje() throws Exception {
        Formulario formulario = abrirFormulario();

        MvcResult resultado = enviar(formulario, CONTACTO, "203.0.113.11",
                "nombre", "Ana", "correo", "ana@ejemplo.c", "asunto", "",
                "cuerpo", "Quiero escribirte sobre el sitio.", "sitioWeb", "")
            .andExpect(status().isBadRequest())
            .andReturn();

        // Los dos formularios están en la misma página: el del boletín no debe recoger el
        // correo del mensaje que se ha enviado mal.
        Matcher valor = Pattern.compile("id=\"correo-newsletter\"[^>]*value=\"([^\"]*)\"").matcher(
                resultado.getResponse().getContentAsString());
        assertThat(valor.find()).isTrue();
        assertThat(valor.group(1)).isEmpty();
    }

    @Test
    void shouldDevolver400WhenElMensajeEsDemasiadoCorto() throws Exception {
        Formulario formulario = abrirFormulario();

        enviar(formulario, CONTACTO, "203.0.113.4",
                "nombre", "Ana", "correo", "ana@ejemplo.com", "asunto", "",
                "cuerpo", "Hola", "sitioWeb", "")
            .andExpect(status().isBadRequest())
            .andExpect(content().string(containsString("el mensaje debe tener entre 10 y 4000 caracteres")));

        assertThat(mensajes.findAll()).isEmpty();
    }

    @Test
    void shouldNoGuardarWhenElCampoTrampaEstaRelleno() throws Exception {
        Formulario formulario = abrirFormulario();

        enviar(formulario, CONTACTO, "203.0.113.5",
                "nombre", "Robot", "correo", "robot@spam.example", "asunto", "Oferta",
                "cuerpo", "Compra mi producto ahora mismo.", "sitioWeb", "http://spam.example")
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/contacto?enviado=1"));

        assertThat(mensajes.findAll()).isEmpty();
    }

    @Test
    void shouldDevolver429WhenLaIpSuperaElLimiteDeMensajes() throws Exception {
        Formulario formulario = abrirFormulario();

        for (int envio = 0; envio < PoliticaDeEnvio.MAX_MENSAJES_POR_IP; envio++) {
            enviar(formulario, CONTACTO, "203.0.113.6",
                    "nombre", "Ana", "correo", "ana@ejemplo.com", "asunto", "",
                    "cuerpo", "Quiero escribirte sobre el sitio.", "sitioWeb", "")
                .andExpect(status().is3xxRedirection());
        }
        enviar(formulario, CONTACTO, "203.0.113.6",
                "nombre", "Ana", "correo", "ana@ejemplo.com", "asunto", "",
                "cuerpo", "Quiero escribirte sobre el sitio.", "sitioWeb", "")
            .andExpect(status().isTooManyRequests())
            .andExpect(content().string(containsString("límite de envíos")));

        assertThat(mensajes.count()).isEqualTo(PoliticaDeEnvio.MAX_MENSAJES_POR_IP);
    }

    @Test
    void shouldGuardarUnaSolaVezWhenSeSuscribeDosVecesConElMismoCorreo() throws Exception {
        Formulario formulario = abrirFormulario();

        for (int alta = 0; alta < 2; alta++) {
            enviar(formulario, NEWSLETTER, "203.0.113.7", "correoBoletin", "Ana@Ejemplo.com", "sitioWeb", "")
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contacto?suscrito=1"));
        }

        assertThat(suscriptores.findAll()).singleElement().satisfies(suscriptor -> {
            assertThat(suscriptor.getCorreo()).isEqualTo("ana@ejemplo.com");
            assertThat(suscriptor.getEstado()).isEqualTo(EstadoSuscriptor.ACTIVO);
        });
    }

    @Test
    void shouldConfirmarElAltaWhenSeRecargaLaPagina() throws Exception {
        mockMvc.perform(get(CONTACTO).param("suscrito", "1"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Tu correo se ha guardado")));
    }

    @Test
    void shouldDevolver400WhenElCorreoDeLaNewsletterNoEsValido() throws Exception {
        Formulario formulario = abrirFormulario();

        enviar(formulario, NEWSLETTER, "203.0.113.8", "correoBoletin", "ana@ejemplo", "sitioWeb", "")
            .andExpect(status().isBadRequest())
            .andExpect(content().string(containsString("indica un correo electrónico válido")));

        assertThat(suscriptores.findAll()).isEmpty();
    }

    @Test
    void shouldNoGuardarWhenElAltaEsAutomatizada() throws Exception {
        Formulario formulario = abrirFormulario();

        enviar(formulario, NEWSLETTER, "203.0.113.9", "correoBoletin", "robot@spam.example", "sitioWeb", "http://spam")
            .andExpect(status().is3xxRedirection());

        assertThat(suscriptores.findAll()).isEmpty();
    }

    @Test
    void shouldDevolver429WhenLaIpSuperaElLimiteDeAltas() throws Exception {
        Formulario formulario = abrirFormulario();

        for (int alta = 0; alta < PoliticaDeEnvio.MAX_ALTAS_POR_IP; alta++) {
            enviar(formulario, NEWSLETTER, "203.0.113.10", "correoBoletin", "alta" + alta + "@ejemplo.com", "sitioWeb", "")
                .andExpect(status().is3xxRedirection());
        }
        enviar(formulario, NEWSLETTER, "203.0.113.10", "correoBoletin", "otra@ejemplo.com", "sitioWeb", "")
            .andExpect(status().isTooManyRequests());

        assertThat(suscriptores.count()).isEqualTo(PoliticaDeEnvio.MAX_ALTAS_POR_IP);
    }

    @Test
    void shouldDejarElFormularioVacioWhenSePideSinEnviar() throws Exception {
        mockMvc.perform(get(CONTACTO))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("value=\"\"")))
            .andExpect(content().string(not(containsString("Tu mensaje se ha guardado"))));
    }

    private record Formulario(Cookie cookie, String token) {
    }

    /** Abre la pagina de contacto y se queda con lo que hace falta para enviar un formulario. */
    private Formulario abrirFormulario() throws Exception {
        MvcResult pagina = mockMvc.perform(get(CONTACTO)).andReturn();
        Matcher token = TOKEN.matcher(pagina.getResponse().getContentAsString());
        assertThat(token.find()).as("el formulario lleva el token CSRF").isTrue();
        return new Formulario(pagina.getResponse().getCookie("XSRF-TOKEN"), token.group(1));
    }

    private ResultActions enviar(Formulario formulario, String ruta, String ip,
                                                                     String... campos) throws Exception {
        var peticion = post(ruta).cookie(formulario.cookie()).param("_csrf", formulario.token()).with(desde(ip));
        for (int campo = 0; campo < campos.length; campo += 2) {
            peticion.param(campos[campo], campos[campo + 1]);
        }
        return mockMvc.perform(peticion);
    }

    /** Cada test usa una IP propia: el limitador de tasa vive en memoria y se comparte entre tests. */
    private static RequestPostProcessor desde(String ip) {
        return peticion -> {
            peticion.setRemoteAddr(ip);
            return peticion;
        };
    }

}
