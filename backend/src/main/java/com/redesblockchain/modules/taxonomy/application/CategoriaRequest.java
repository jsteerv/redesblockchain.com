package com.redesblockchain.modules.taxonomy.application;

import com.redesblockchain.shared.domain.Slugs;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos de una categoria, tanto para crearla como para editarla. */
public record CategoriaRequest(
        @NotBlank @Size(max = 120, message = "{limite.caracteres}") String name,
        @NotBlank @Size(max = 140, message = "{limite.caracteres}")
        @Pattern(regexp = Slugs.FORMATO, message = "{slug.formato}") String slug) {
}
