package com.redesblockchain.modules.users.application;

import com.redesblockchain.modules.users.domain.PoliticaDeAcceso;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cambio de contrasena. La actual solo es obligatoria cuando el usuario cambia la suya:
 * un ADMIN puede restablecer la de otro sin conocerla.
 */
public record PasswordRequest(
        String currentPassword,
        @NotBlank @Size(min = PoliticaDeAcceso.LONGITUD_MINIMA_PASSWORD, max = 100,
                message = "{password.longitud}") String newPassword) {
}
