package com.redesblockchain.modules.devlog.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Map;

/**
 * Datos de una entrada del DevLog. El formato y las reglas de escritura estan en
 * docs/CONTENIDO.md; aqui solo se valida la forma.
 */
public record DevLogRequest(
        @NotBlank @Size(max = 10, message = "{limite.caracteres}")
        @Pattern(regexp = "^S\\d+$", message = "{sesion.formato}") String sessionCode,
        @NotNull LocalDate executedOn,
        @NotBlank @Size(max = 160, message = "{limite.caracteres}") String title,
        @NotBlank @Size(max = 400, message = "{limite.caracteres}") String summary,
        @NotBlank String stepsMd,
        /** Chips de metricas: solo lo medido (tests, cobertura, commits...). */
        Map<String, Object> metrics) {
}
