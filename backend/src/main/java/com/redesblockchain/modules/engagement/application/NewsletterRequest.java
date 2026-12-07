package com.redesblockchain.modules.engagement.application;

import com.redesblockchain.modules.engagement.domain.Correo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos del formulario de alta de newsletter. El campo trampa descarta los envios
 * automatizados.
 *
 * <p>El correo se llama distinto del de contacto a propósito: los dos formularios están
 * en la misma página, y Thymeleaf rellena un campo vacío con el parámetro de la petición
 * que tenga su nombre. Con el mismo nombre, un fallo en el formulario de contacto
 * dejaba el correo escrito en el del boletín.
 */
public record NewsletterRequest(
        @NotBlank(message = "{newsletter.correo}")
        @Pattern(regexp = Correo.FORMATO, message = "{newsletter.correo}")
        @Size(max = Correo.LONGITUD_MAXIMA, message = "{limite.caracteres}") String correoBoletin,
        String sitioWeb) {
}
