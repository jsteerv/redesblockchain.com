package com.redesblockchain.shared.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.io.IOException;
import java.net.URI;

/**
 * Construye y escribe el cuerpo de error de la API (RFC 7807) con el codigo interno estable.
 * Lo usan el manejador de excepciones de los controladores, el de la cadena de filtros y el
 * de las rutas sin controlador, para que todos los errores se vean igual.
 */
public final class Problema {

    private Problema() {
    }

    public static ProblemDetail crear(HttpStatus estado, String codigo, String titulo,
                                      String detalle, String instancia) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        problema.setType(URI.create("/errores/" + codigo));
        problema.setInstance(URI.create(instancia));
        problema.setProperty("code", codigo);
        return problema;
    }

    /** Escribe el problema como application/problem+json con el estado que lleva. */
    public static void escribir(HttpServletResponse respuesta, ObjectMapper mapper, ProblemDetail problema) {
        respuesta.setStatus(problema.getStatus());
        respuesta.setContentType("application/problem+json;charset=UTF-8");
        try {
            mapper.writeValue(respuesta.getOutputStream(), problema);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo escribir la respuesta de error", e);
        }
    }
}
