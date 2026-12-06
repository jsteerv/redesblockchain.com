package com.redesblockchain.modules.content.api;

import com.redesblockchain.config.OpenApiConfig;
import com.redesblockchain.modules.content.application.PageService;
import com.redesblockchain.modules.content.application.PaginaDto;
import com.redesblockchain.modules.content.application.PaginaRequest;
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

/** API de las paginas fijas del sitio (por ejemplo, «Acerca de»). */
@RestController
@RequestMapping("/api/v1/paginas")
@PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
@Validated
@Tag(name = "Páginas")
public class PaginaApiController {

    private final PageService paginas;

    public PaginaApiController(PageService paginas) {
        this.paginas = paginas;
    }

    @GetMapping
    @Operation(summary = "Listar las páginas de cualquier estado")
    public RespuestaPaginada<PaginaDto> listar(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(Paginacion.TAMANO_MAXIMO) int size) {
        return RespuestaPaginada.de(paginas.listar(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una página con su cuerpo en Markdown")
    public PaginaDto obtener(@PathVariable @Positive Long id) {
        return paginas.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Crear una página en borrador")
    public ResponseEntity<PaginaDto> crear(@Valid @RequestBody PaginaRequest datos,
                                           @AuthenticationPrincipal UsuarioAutenticado actor) {
        PaginaDto creada = paginas.crear(datos, actor.getId());
        URI ubicacion = UriComponentsBuilder.fromPath("/api/v1/paginas/{id}")
                .buildAndExpand(creada.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una página")
    public PaginaDto editar(@PathVariable @Positive Long id,
                            @Valid @RequestBody PaginaRequest datos,
                            @AuthenticationPrincipal UsuarioAutenticado actor) {
        return paginas.editar(id, datos, actor.getId());
    }

    @PostMapping("/{id}/publicar")
    @Operation(summary = "Publicar una página: pasa a ser visible en el sitio")
    public PaginaDto publicar(@PathVariable @Positive Long id,
                              @AuthenticationPrincipal UsuarioAutenticado actor) {
        return paginas.publicar(id, actor.getId());
    }
}
