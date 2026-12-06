package com.redesblockchain.modules.content.application;

import com.redesblockchain.shared.domain.Slugs;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * Datos para editar un articulo. Lleva la version que el cliente leyo: si el articulo
 * ha cambiado desde entonces, la edicion se rechaza en lugar de pisar el cambio ajeno.
 */
public record ArticuloEditado(
        @NotBlank @Size(max = 200, message = "{limite.caracteres}") String title,
        @NotBlank @Size(max = 220, message = "{limite.caracteres}")
        @Pattern(regexp = Slugs.FORMATO, message = "{slug.formato}") String slug,
        @Size(max = 500, message = "{limite.caracteres}") String summary,
        @NotBlank String contentMd,
        @Positive Long categoryId,
        Set<@Positive Long> tagIds,
        @NotNull @PositiveOrZero Long version) {
}
