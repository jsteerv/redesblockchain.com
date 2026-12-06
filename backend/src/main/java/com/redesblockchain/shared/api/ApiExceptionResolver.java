package com.redesblockchain.shared.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Errores de /api que se producen antes de llegar a un controlador: una ruta que no
 * existe, un metodo que la ruta no admite o un formato que no se puede servir.
 *
 * <p>Los resuelve Spring MVC antes que las anotaciones de los controladores, asi que
 * se responden aqui con el formato de la API. Fuera de /api no hace nada: el sitio
 * publico sigue con sus paginas de error.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionResolver implements HandlerExceptionResolver {

    private final ObjectMapper mapper;

    public ApiExceptionResolver(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public ModelAndView resolveException(HttpServletRequest peticion, HttpServletResponse respuesta,
                                         Object handler, Exception excepcion) {
        if (!peticion.getRequestURI().startsWith("/api/")) {
            return null;
        }
        Error error = errorDe(excepcion, peticion);
        if (error == null) {
            return null;
        }
        Problema.escribir(respuesta, mapper, Problema.crear(error.estado(), error.codigo(),
                error.titulo(), error.detalle(), peticion.getRequestURI()));
        return new ModelAndView();
    }

    private record Error(HttpStatus estado, String codigo, String titulo, String detalle) {
    }

    private static Error errorDe(Exception excepcion, HttpServletRequest peticion) {
        if (excepcion instanceof NoResourceFoundException) {
            return new Error(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Ruta no encontrada",
                    "No existe la ruta " + peticion.getRequestURI());
        }
        if (excepcion instanceof HttpRequestMethodNotSupportedException metodo) {
            return new Error(HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED", "Metodo no permitido",
                    "El metodo " + metodo.getMethod() + " no se admite en esta ruta.");
        }
        if (excepcion instanceof HttpMediaTypeNotSupportedException) {
            return new Error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_MEDIA_TYPE",
                    "Tipo de contenido no soportado", "El contenido debe enviarse como JSON.");
        }
        if (excepcion instanceof HttpMediaTypeNotAcceptableException) {
            return new Error(HttpStatus.NOT_ACCEPTABLE, "NOT_ACCEPTABLE", "Formato no aceptable",
                    "La respuesta no se puede servir en el formato pedido.");
        }
        return null;
    }
}
