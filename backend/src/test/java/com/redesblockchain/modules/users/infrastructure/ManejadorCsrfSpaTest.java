package com.redesblockchain.modules.users.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;

import static org.assertj.core.api.Assertions.assertThat;

class ManejadorCsrfSpaTest {

    private static final CsrfToken TOKEN = new DefaultCsrfToken("X-XSRF-TOKEN", "_csrf", "token-real-de-la-cookie");

    private static MockHttpServletRequest peticionConCabecera(String valor) {
        MockHttpServletRequest peticion = new MockHttpServletRequest();
        peticion.addHeader(TOKEN.getHeaderName(), valor);
        return peticion;
    }

    @Test
    void shouldDevolverElTokenRealWhenVieneEnLaCabecera() {
        assertThat(new ManejadorCsrfSpa().resolveCsrfTokenValue(peticionConCabecera(TOKEN.getToken()), TOKEN))
                .isEqualTo(TOKEN.getToken());
    }

    @Test
    void shouldDescartarElTokenRealWhenVieneEnElParametro() {
        MockHttpServletRequest peticion = new MockHttpServletRequest();
        peticion.setParameter(TOKEN.getParameterName(), TOKEN.getToken());

        assertThat(new ManejadorCsrfSpa().resolveCsrfTokenValue(peticion, TOKEN)).isNull();
    }

    @Test
    void shouldAceptarElTokenEnmascaradoWhenVieneEnElParametro() {
        ManejadorCsrfSpa manejador = new ManejadorCsrfSpa();
        MockHttpServletRequest peticion = new MockHttpServletRequest();
        manejador.handle(peticion, new MockHttpServletResponse(), () -> TOKEN);
        CsrfToken enmascarado = (CsrfToken) peticion.getAttribute(CsrfToken.class.getName());
        assertThat(enmascarado.getToken()).isNotEqualTo(TOKEN.getToken());

        peticion.setParameter(TOKEN.getParameterName(), enmascarado.getToken());

        assertThat(manejador.resolveCsrfTokenValue(peticion, TOKEN)).isEqualTo(TOKEN.getToken());
    }

    /** Por que hace falta este manejador: el de por defecto descarta el valor real de la cookie. */
    @Test
    void shouldDescartarElTokenRealWhenSeUsaElManejadorPorDefecto() {
        assertThat(new XorCsrfTokenRequestAttributeHandler()
                .resolveCsrfTokenValue(peticionConCabecera(TOKEN.getToken()), TOKEN)).isNull();
    }
}
