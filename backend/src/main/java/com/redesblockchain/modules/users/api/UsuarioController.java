package com.redesblockchain.modules.users.api;

import com.redesblockchain.modules.users.application.PasswordRequest;
import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import com.redesblockchain.modules.users.application.UsuarioRequest;
import com.redesblockchain.modules.users.application.UsuarioResumen;
import com.redesblockchain.modules.users.application.UsuarioService;
import com.redesblockchain.modules.users.domain.Role;
import com.redesblockchain.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

/** Gestion de usuarios del panel. Solo el ADMIN, salvo el cambio de la propia contrasena. */
@RestController
@RequestMapping("/api/v1/usuarios")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
@Tag(name = "Usuarios")
public class UsuarioController {

    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    @Operation(summary = "Listar los usuarios del panel")
    public List<UsuarioResumen> listar() {
        return usuarios.listar();
    }

    @PostMapping
    @Operation(summary = "Dar de alta un usuario con uno o varios roles")
    public ResponseEntity<UsuarioResumen> crear(@Valid @RequestBody UsuarioRequest datos,
                                                @AuthenticationPrincipal UsuarioAutenticado actor) {
        UsuarioResumen creado = usuarios.crear(datos.email(), datos.displayName(), datos.password(),
                datos.roles(), actor.getId());
        URI ubicacion = UriComponentsBuilder.fromPath("/api/v1/usuarios/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}/password")
    @PreAuthorize("hasRole('ADMIN') or #id == principal.id")
    @Operation(summary = "Cambiar la contraseña de un usuario (el ADMIN puede restablecer la de cualquiera)")
    public ResponseEntity<Void> cambiarPassword(@PathVariable Long id,
                                                @Valid @RequestBody PasswordRequest datos,
                                                @AuthenticationPrincipal UsuarioAutenticado actor) {
        boolean esAdmin = actor.getRoles().contains(Role.ADMIN);
        usuarios.cambiarPassword(actor.getId(), esAdmin, id, datos.currentPassword(), datos.newPassword());
        return ResponseEntity.noContent().build();
    }
}
