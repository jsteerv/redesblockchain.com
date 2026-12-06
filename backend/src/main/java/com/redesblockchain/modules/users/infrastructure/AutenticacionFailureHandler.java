package com.redesblockchain.modules.users.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redesblockchain.modules.users.application.LimiteDeTasaExcedido;
import com.redesblockchain.shared.api.Problema;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import java.io.IOException;

/**
 * Respuesta a un login fallido. Credenciales incorrectas y cuenta bloqueada devuelven
 * al formulario con un parametro que la pagina muestra; el limite de tasa responde 429
 * con el formato de error de la API, que es lo que espera un cliente programatico.
 */
public class AutenticacionFailureHandler implements AuthenticationFailureHandler {

    private final ObjectMapper mapper;

    public AutenticacionFailureHandler(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest peticion, HttpServletResponse respuesta,
                                        AuthenticationException excepcion) throws IOException, ServletException {
        if (excepcion instanceof LimiteDeTasaExcedido limite) {
            responderLimiteDeTasa(peticion, respuesta, limite);
            return;
        }
        String destino = excepcion instanceof LockedException ? "/admin/login?bloqueado" : "/admin/login?error";
        respuesta.sendRedirect(destino);
    }

    private void responderLimiteDeTasa(HttpServletRequest peticion, HttpServletResponse respuesta,
                                       LimiteDeTasaExcedido limite) throws IOException {
        long espera = limite.getEsperaSegundos();
        ProblemDetail problema = Problema.crear(HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMITED",
                "Demasiados intentos", "Se ha superado el limite de intentos de inicio de sesion. "
                        + "Vuelve a intentarlo en " + espera + " segundos.", peticion.getRequestURI());
        respuesta.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        respuesta.setHeader("Retry-After", String.valueOf(espera));
        respuesta.setContentType("application/problem+json;charset=UTF-8");
        mapper.writeValue(respuesta.getOutputStream(), problema);
    }
}
