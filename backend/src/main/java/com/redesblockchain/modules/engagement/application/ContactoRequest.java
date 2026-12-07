package com.redesblockchain.modules.engagement.application;

import com.redesblockchain.modules.engagement.domain.Correo;
import com.redesblockchain.modules.engagement.domain.MensajeContacto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos del formulario de contacto. El campo trampa no lo ve una persona: lo rellenan
 * los formularios automatizados y su presencia descarta el envio.
 */
public record ContactoRequest(
        @NotBlank(message = "{contacto.nombre}")
        @Size(max = MensajeContacto.LONGITUD_MAXIMA_NOMBRE, message = "{limite.caracteres}") String nombre,
        @NotBlank(message = "{contacto.correo}")
        @Pattern(regexp = Correo.FORMATO, message = "{contacto.correo}")
        @Size(max = Correo.LONGITUD_MAXIMA, message = "{limite.caracteres}") String correo,
        @Size(max = MensajeContacto.LONGITUD_MAXIMA_ASUNTO, message = "{limite.caracteres}") String asunto,
        @NotBlank(message = "{contacto.cuerpo}")
        @Size(min = 10, max = MensajeContacto.LONGITUD_MAXIMA_CUERPO, message = "{contacto.cuerpo.largo}") String cuerpo,
        String sitioWeb) {
}
