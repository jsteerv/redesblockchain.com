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
 * Respuesta a un login fallido. El limite de tasa responde 429 con el formato de error
 * de la API. Credenciales incorrectas y cuenta bloqueada devuelven un 401 o un 423 a
 * quien pide JSON (la SPA) y una redireccion al formulario a quien no (un navegador sin
 * JavaScript).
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
        boolean bloqueada = excepcion instanceof LockedException;
        if (pideJson(peticion)) {
            responderJson(peticion, respuesta, bloqueada);
            return;
        }
        respuesta.sendRedirect(bloqueada ? "/admin/login?bloqueado" : "/admin/login?error");
    }

    private static boolean pideJson(HttpServletRequest peticion) {
        String accept = peticion.getHeader("Accept");
        return accept != null && accept.contains("application/json");
    }

    private void responderJson(HttpServletRequest peticion, HttpServletResponse respuesta, boolean bloqueada)
            throws IOException {
        ProblemDetail problema = bloqueada
                ? Problema.crear(HttpStatus.LOCKED, "CUENTA_BLOQUEADA", "Cuenta bloqueada",
                        "La cuenta esta bloqueada temporalmente por exceso de intentos. Vuelve a intentarlo mas tarde.",
                        peticion.getRequestURI())
                : Problema.crear(HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS", "Credenciales no validas",
                        "El correo o la contrasena no son correctos.", peticion.getRequestURI());
        Problema.escribir(respuesta, mapper, problema);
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
