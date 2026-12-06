package com.redesblockchain.modules.users.infrastructure;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.util.StringUtils;

import java.util.function.Supplier;

/**
 * Manejador del token CSRF para una SPA que lo lee de la cookie.
 *
 * <p>El manejador por defecto de Spring Security 6 ({@code XorCsrfTokenRequestAttributeHandler})
 * solo acepta el token enmascarado: el valor real de la cookie enviado en la cabecera
 * se descarta y la peticion se rechaza con 403. Aqui la cabecera se resuelve tal cual
 * y el parametro {@code _csrf} de un formulario sigue la regla del enmascarado.
 *
 * <p>El token que se expone en la respuesta va enmascarado (proteccion BREACH), y al
 * pedirlo aqui se obliga a que la cookie con el valor real quede escrita.
 */
public final class ManejadorCsrfSpa implements CsrfTokenRequestHandler {

    private final CsrfTokenRequestHandler plano = new CsrfTokenRequestAttributeHandler();
    private final CsrfTokenRequestHandler enmascarado = new XorCsrfTokenRequestAttributeHandler();

    @Override
    public void handle(HttpServletRequest peticion, HttpServletResponse respuesta, Supplier<CsrfToken> token) {
        this.enmascarado.handle(peticion, respuesta, token);
        token.get();
    }

    @Override
    public String resolveCsrfTokenValue(HttpServletRequest peticion, CsrfToken token) {
        String cabecera = peticion.getHeader(token.getHeaderName());
        return (StringUtils.hasText(cabecera) ? this.plano : this.enmascarado)
                .resolveCsrfTokenValue(peticion, token);
    }
}
