package com.redesblockchain.modules.content.api;

import com.redesblockchain.config.OpenApiConfig;
import com.redesblockchain.modules.content.application.ArticuloDetalle;
import com.redesblockchain.modules.content.application.ArticuloEditado;
import com.redesblockchain.modules.content.application.ArticuloNuevo;
import com.redesblockchain.modules.content.application.ArticuloResumen;
import com.redesblockchain.modules.content.application.RevisionDto;
import com.redesblockchain.modules.content.application.VistaPreviaDto;
import com.redesblockchain.modules.content.application.VistaPreviaRequest;
import com.redesblockchain.modules.content.application.ArticleService;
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
import jakarta.validation.constraints.Size;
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

/**
 * API de articulos del panel. No hay borrado: un articulo se retira del sitio
 * archivandolo, que es una operacion reversible y queda auditada.
 */
@RestController
@RequestMapping("/api/v1/articulos")
@PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
@Validated
@Tag(name = "Artículos")
public class ArticuloApiController {

    private final ArticleService articulos;

    public ArticuloApiController(ArticleService articulos) {
        this.articulos = articulos;
    }

    @GetMapping
    @Operation(summary = "Listar los artículos de cualquier estado",
            description = "El parametro status admite BORRADOR, PUBLICADO o ARCHIVADO. "
                    + "El parametro q filtra por título o slug que lo contengan.")
    public RespuestaPaginada<ArticuloResumen> listar(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(Paginacion.TAMANO_MAXIMO) int size,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "q", required = false) @Size(max = 100, message = "{limite.caracteres}") String q) {
        return RespuestaPaginada.de(articulos.listar(page, size, status, q));
    }

    @PostMapping("/vista-previa")
    @Operation(summary = "Renderizar Markdown como lo verá el sitio público",
            description = "Usa el mismo renderizador que las páginas públicas, así que la vista previa "
                    + "del editor coincide con el artículo publicado.")
    public VistaPreviaDto vistaPrevia(@Valid @RequestBody VistaPreviaRequest datos) {
        return new VistaPreviaDto(articulos.vistaPrevia(datos.markdown()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un artículo con su cuerpo en Markdown")
    public ArticuloDetalle obtener(@PathVariable @Positive Long id) {
        return articulos.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Crear un artículo en borrador")
    public ResponseEntity<ArticuloDetalle> crear(@Valid @RequestBody ArticuloNuevo datos,
                                                 @AuthenticationPrincipal UsuarioAutenticado actor) {
        ArticuloDetalle creado = articulos.crear(datos, actor.getId());
        URI ubicacion = UriComponentsBuilder.fromPath("/api/v1/articulos/{id}")
                .buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar un artículo",
            description = "Hay que enviar la version leida: si el artículo ha cambiado, responde 409.")
    public ArticuloDetalle editar(@PathVariable @Positive Long id,
                                  @Valid @RequestBody ArticuloEditado datos,
                                  @AuthenticationPrincipal UsuarioAutenticado actor) {
        return articulos.editar(id, datos, actor.getId());
    }

    @GetMapping("/{id}/revisiones")
    @Operation(summary = "Historial de versiones del contenido de un artículo",
            description = "La versión más reciente primero. Cada creación y cada edición guardan una copia.")
    public RespuestaPaginada<RevisionDto> revisiones(
            @PathVariable @Positive Long id,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(Paginacion.TAMANO_MAXIMO) int size) {
        return RespuestaPaginada.de(articulos.listarRevisiones(id, page, size));
    }

    @PostMapping("/{id}/publicar")
    @Operation(summary = "Publicar un artículo: pasa a ser visible en el sitio")
    public ArticuloDetalle publicar(@PathVariable @Positive Long id,
                                    @AuthenticationPrincipal UsuarioAutenticado actor) {
        return articulos.publicar(id, actor.getId());
    }

    @PostMapping("/{id}/desarchivar")
    @Operation(summary = "Desarchivar un artículo: vuelve a borrador para poder editarlo")
    public ArticuloDetalle desarchivar(@PathVariable @Positive Long id,
                                       @AuthenticationPrincipal UsuarioAutenticado actor) {
        return articulos.desarchivar(id, actor.getId());
    }

    @PostMapping("/{id}/archivar")
    @Operation(summary = "Archivar un artículo: deja de ser visible en el sitio")
    public ArticuloDetalle archivar(@PathVariable @Positive Long id,
                                    @AuthenticationPrincipal UsuarioAutenticado actor) {
        return articulos.archivar(id, actor.getId());
    }
}
