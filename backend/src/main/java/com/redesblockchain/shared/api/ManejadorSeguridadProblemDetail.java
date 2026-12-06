package com.redesblockchain.shared.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;

/**
 * Responde a los rechazos de la cadena de filtros (sin sesion, sin permiso, sin CSRF)
 * con el mismo formato que el resto de la API: un ProblemDetail con codigo interno.
 *
 * <p>Sin esto, un 401 de la API seria una redireccion a la pagina de login y un 403
 * seria la pagina de error por defecto del contenedor.
 */
public class ManejadorSeguridadProblemDetail implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper mapper;

    public ManejadorSeguridadProblemDetail(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void commence(HttpServletRequest peticion, HttpServletResponse respuesta,
                         AuthenticationException excepcion) {
        Problema.escribir(respuesta, mapper, Problema.crear(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED",
                "No autenticado", "Inicia sesion para acceder a este recurso.", peticion.getRequestURI()));
    }

    @Override
    public void handle(HttpServletRequest peticion, HttpServletResponse respuesta,
                       AccessDeniedException excepcion) {
        boolean csrf = excepcion instanceof CsrfException;
        Problema.escribir(respuesta, mapper, csrf
                ? Problema.crear(HttpStatus.FORBIDDEN, "CSRF_INVALID", "Token CSRF invalido",
                        "Falta el token CSRF o no corresponde a la sesion.", peticion.getRequestURI())
                : Problema.crear(HttpStatus.FORBIDDEN, "FORBIDDEN", "Acceso denegado",
                        "No tienes permiso para esta operacion.", peticion.getRequestURI()));
    }
}
