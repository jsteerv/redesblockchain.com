package com.redesblockchain.modules.devlog.api;

import com.redesblockchain.config.OpenApiConfig;
import com.redesblockchain.modules.devlog.application.DevLogDto;
import com.redesblockchain.modules.devlog.application.DevLogRequest;
import com.redesblockchain.modules.devlog.application.DevLogService;
import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import com.redesblockchain.shared.api.RespuestaPaginada;
import com.redesblockchain.shared.application.Paginacion;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

/** API de las entradas del DevLog: una por sesion de trabajo (docs/CONTENIDO.md). */
@RestController
@RequestMapping("/api/v1/devlog/entradas")
@PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
@Validated
@Tag(name = "DevLog")
public class DevLogApiController {

    private final DevLogService devlog;

    public DevLogApiController(DevLogService devlog) {
        this.devlog = devlog;
    }

    @GetMapping
    @Operation(summary = "Listar las entradas del DevLog de cualquier estado")
    public RespuestaPaginada<DevLogDto> listar(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(Paginacion.TAMANO_MAXIMO) int size) {
        return RespuestaPaginada.de(devlog.listar(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una entrada del DevLog")
    public DevLogDto obtener(@PathVariable @Positive Long id) {
        return devlog.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Crear una entrada del DevLog en borrador")
    public ResponseEntity<DevLogDto> crear(@Valid @RequestBody DevLogRequest datos,
                                           @AuthenticationPrincipal UsuarioAutenticado actor) {
        DevLogDto creada = devlog.crear(datos, actor.getId());
        URI ubicacion = UriComponentsBuilder.fromPath("/api/v1/devlog/entradas/{id}")
                .buildAndExpand(creada.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una entrada del DevLog")
    public DevLogDto editar(@PathVariable @Positive Long id,
                            @Valid @RequestBody DevLogRequest datos,
                            @AuthenticationPrincipal UsuarioAutenticado actor) {
        return devlog.editar(id, datos, actor.getId());
    }

    @PostMapping("/{id}/publicar")
    @Operation(summary = "Publicar una entrada del DevLog: pasa a ser visible en el sitio")
    public DevLogDto publicar(@PathVariable @Positive Long id,
                              @AuthenticationPrincipal UsuarioAutenticado actor) {
        return devlog.publicar(id, actor.getId());
    }
}
