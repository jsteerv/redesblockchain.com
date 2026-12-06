package com.redesblockchain.modules.content.application;

import com.redesblockchain.shared.domain.Slugs;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos de una pagina fija, tanto para crearla como para editarla. */
public record PaginaRequest(
        @NotBlank @Size(max = 200, message = "{limite.caracteres}") String title,
        @NotBlank @Size(max = 220, message = "{limite.caracteres}")
        @Pattern(regexp = Slugs.FORMATO, message = "{slug.formato}") String slug,
        @NotBlank String contentMd) {
}
