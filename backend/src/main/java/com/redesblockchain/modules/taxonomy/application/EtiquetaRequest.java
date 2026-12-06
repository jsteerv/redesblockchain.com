package com.redesblockchain.modules.taxonomy.application;

import com.redesblockchain.shared.domain.Slugs;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos de una etiqueta, tanto para crearla como para editarla. */
public record EtiquetaRequest(
        @NotBlank @Size(max = 80, message = "{limite.caracteres}") String name,
        @NotBlank @Size(max = 100, message = "{limite.caracteres}")
        @Pattern(regexp = Slugs.FORMATO, message = "{slug.formato}") String slug) {
}
