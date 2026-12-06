package com.redesblockchain.modules.users.application;

import com.redesblockchain.modules.users.domain.PoliticaDeAcceso;
import com.redesblockchain.modules.users.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** Datos para dar de alta un usuario del panel. */
public record UsuarioRequest(
        @NotBlank @Email @Size(max = 200, message = "{limite.caracteres}") String email,
        @NotBlank @Size(max = 120, message = "{limite.caracteres}") String displayName,
        @NotBlank @Size(min = PoliticaDeAcceso.LONGITUD_MINIMA_PASSWORD, max = 100,
                message = "{password.longitud}") String password,
        @NotEmpty Set<@Pattern(regexp = "ADMIN|EDITOR", message = "{rol.formato}") String> roles) {
}
