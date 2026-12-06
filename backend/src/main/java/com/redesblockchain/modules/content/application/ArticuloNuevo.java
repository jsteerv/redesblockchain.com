package com.redesblockchain.modules.content.application;

import com.redesblockchain.shared.domain.Slugs;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** Datos para crear un articulo. Nace en BORRADOR: publicarlo es una operacion aparte. */
public record ArticuloNuevo(
        @NotBlank @Size(max = 200, message = "{limite.caracteres}") String title,
        @NotBlank @Size(max = 220, message = "{limite.caracteres}")
        @Pattern(regexp = Slugs.FORMATO, message = "{slug.formato}") String slug,
        @Size(max = 500, message = "{limite.caracteres}") String summary,
        @NotBlank String contentMd,
        @Positive Long categoryId,
        Set<@Positive Long> tagIds) {
}
