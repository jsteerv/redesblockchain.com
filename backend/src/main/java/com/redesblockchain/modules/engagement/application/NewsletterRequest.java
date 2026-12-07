package com.redesblockchain.modules.engagement.application;

import com.redesblockchain.modules.engagement.domain.Correo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos del formulario de alta de newsletter. El campo trampa descarta los envios automatizados. */
public record NewsletterRequest(
        @NotBlank(message = "{newsletter.correo}")
        @Pattern(regexp = Correo.FORMATO, message = "{newsletter.correo}")
        @Size(max = Correo.LONGITUD_MAXIMA, message = "{limite.caracteres}") String correo,
        String sitioWeb) {
}
