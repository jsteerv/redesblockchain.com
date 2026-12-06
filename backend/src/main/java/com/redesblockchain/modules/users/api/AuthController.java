package com.redesblockchain.modules.users.api;

import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import com.redesblockchain.modules.users.application.UsuarioResumen;
import com.redesblockchain.modules.users.application.UsuarioService;
import com.redesblockchain.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Sesion del panel: token CSRF y usuario autenticado. */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Sesión")
public class AuthController {

    private final UsuarioService usuarios;

    public AuthController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/csrf")
    @Operation(summary = "Obtener el token CSRF de la sesión")
    public CsrfDto csrf(CsrfToken token) {
        return new CsrfDto(token.getHeaderName(), token.getParameterName(), token.getToken());
    }

    @GetMapping("/me")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
    @Operation(summary = "Usuario de la sesión actual")
    public UsuarioResumen me(@AuthenticationPrincipal UsuarioAutenticado autenticado) {
        return usuarios.obtener(autenticado.getId());
    }
}
