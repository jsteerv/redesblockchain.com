package com.redesblockchain.shared.api;

import com.redesblockchain.shared.domain.Conflicto;
import com.redesblockchain.shared.domain.RecursoNoEncontrado;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.List;
import java.util.Map;

/**
 * Traduccion de excepciones a RFC 7807 (ProblemDetail). Un solo punto de salida.
 *
 * <p>Solo se aplica a los controladores de la API: el sitio publico sigue mostrando
 * sus propias paginas de error.
 */
@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNoEncontrado.class)
    public ProblemDetail noEncontrado(RecursoNoEncontrado ex, HttpServletRequest peticion) {
        return Problema.crear(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Recurso no encontrado",
                ex.getMessage(), peticion.getRequestURI());
    }

    @ExceptionHandler(Conflicto.class)
    public ProblemDetail conflicto(Conflicto ex, HttpServletRequest peticion) {
        return Problema.crear(HttpStatus.CONFLICT, ex.getCodigo(), "Conflicto con el estado del recurso",
                ex.getMessage(), peticion.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validacion(MethodArgumentNotValidException ex, HttpServletRequest peticion) {
        List<Map<String, String>> errores = ex.getBindingResult().getFieldErrors().stream()
                .map(GlobalExceptionHandler::campo)
                .toList();
        ProblemDetail problema = Problema.crear(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                "Solicitud invalida", "Uno o mas campos no son validos.", peticion.getRequestURI());
        problema.setProperty("errors", errores);
        return problema;
    }

    /** Validacion de parametros de consulta y de ruta ({@code @Min}, {@code @Max}...). */
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail validacionDeParametros(ConstraintViolationException ex, HttpServletRequest peticion) {
        List<Map<String, String>> errores = ex.getConstraintViolations().stream()
                .map(GlobalExceptionHandler::parametro)
                .toList();
        ProblemDetail problema = Problema.crear(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                "Solicitud invalida", "Uno o mas parametros no son validos.", peticion.getRequestURI());
        problema.setProperty("errors", errores);
        return problema;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ProblemDetail cuerpoIlegible(Exception ex, HttpServletRequest peticion) {
        return Problema.crear(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST", "Solicitud mal formada",
                "El cuerpo o un parametro no tiene el formato esperado.", peticion.getRequestURI());
    }

    /** El archivo supera el limite de la subida, lo detecte el contenedor o el caso de uso. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail archivoDemasiadoGrande(MaxUploadSizeExceededException ex, HttpServletRequest peticion) {
        return Problema.crear(HttpStatus.PAYLOAD_TOO_LARGE, "ARCHIVO_DEMASIADO_GRANDE", "Archivo demasiado grande",
                "El archivo supera el tamano maximo permitido.", peticion.getRequestURI());
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ProblemDetail faltaUnaParte(MissingServletRequestPartException ex, HttpServletRequest peticion) {
        return Problema.crear(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST", "Solicitud mal formada",
                "Falta la parte '" + ex.getRequestPartName() + "' en el formulario.", peticion.getRequestURI());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail argumentoInvalido(IllegalArgumentException ex, HttpServletRequest peticion) {
        return Problema.crear(HttpStatus.BAD_REQUEST, "INVALID_ARGUMENT", "Solicitud invalida",
                ex.getMessage(), peticion.getRequestURI());
    }

    /** Permiso insuficiente evaluado dentro del controlador ({@code @PreAuthorize}). */
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail accesoDenegado(AccessDeniedException ex, HttpServletRequest peticion) {
        return Problema.crear(HttpStatus.FORBIDDEN, "FORBIDDEN", "Acceso denegado",
                "No tienes permiso para esta operacion.", peticion.getRequestURI());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail noAutenticado(AuthenticationException ex, HttpServletRequest peticion) {
        return Problema.crear(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "No autenticado",
                "Las credenciales no son validas.", peticion.getRequestURI());
    }

    /**
     * Red de seguridad del bloqueo optimista: si dos peticiones modifican el mismo articulo
     * a la vez, la segunda choca con la version de la primera y se rechaza entera.
     */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail versionDesactualizada(ObjectOptimisticLockingFailureException ex, HttpServletRequest peticion) {
        return Problema.crear(HttpStatus.CONFLICT, "VERSION_DESACTUALIZADA", "Conflicto con el estado del recurso",
                "El recurso ha cambiado desde que lo abriste. Vuelve a cargarlo.", peticion.getRequestURI());
    }

    /** Red de seguridad de la base de datos: restriccion de unicidad o de clave ajena. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integridad(DataIntegrityViolationException ex, HttpServletRequest peticion) {
        LOG.warn("Violacion de integridad en {}", peticion.getRequestURI());
        return Problema.crear(HttpStatus.CONFLICT, "INTEGRITY_VIOLATION", "Conflicto con el estado del recurso",
                "La operacion choca con otro dato existente o con un cambio reciente.", peticion.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail inesperado(Exception ex, HttpServletRequest peticion) {
        LOG.error("Error no controlado en {}", peticion.getRequestURI(), ex);
        return Problema.crear(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Error interno",
                "No se pudo procesar la solicitud.", peticion.getRequestURI());
    }

    /** El campo de un elemento de una coleccion llega como "roles[]": se quita el sufijo. */
    private static Map<String, String> campo(FieldError error) {
        return Map.of("field", error.getField().replace("[]", ""),
                "message", String.valueOf(error.getDefaultMessage()));
    }

    /** La ruta de una violacion de parametro es "metodo.parametro": se queda con el parametro. */
    private static Map<String, String> parametro(ConstraintViolation<?> violacion) {
        String ruta = violacion.getPropertyPath().toString();
        String campo = ruta.contains(".") ? ruta.substring(ruta.lastIndexOf('.') + 1) : ruta;
        return Map.of("field", campo, "message", violacion.getMessage());
    }
}
