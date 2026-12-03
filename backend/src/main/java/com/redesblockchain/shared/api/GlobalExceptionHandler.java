package com.redesblockchain.shared.api;

import com.redesblockchain.modules.content.application.ArticleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduccion de excepciones a RFC 7807 (ProblemDetail). Un solo punto de salida.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ArticleService.ArticleNotFound.class)
    public ProblemDetail notFound(ArticleService.ArticleNotFound ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Recurso no encontrado");
        problem.setProperty("code", "ARTICLE_NOT_FOUND");
        return problem;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail badRequest(IllegalArgumentException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Solicitud invalida");
        problem.setProperty("code", "INVALID_ARGUMENT");
        return problem;
    }
}
