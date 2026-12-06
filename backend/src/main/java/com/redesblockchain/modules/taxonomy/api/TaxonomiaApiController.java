package com.redesblockchain.modules.taxonomy.api;

import com.redesblockchain.config.OpenApiConfig;
import com.redesblockchain.modules.taxonomy.application.CategoriaRequest;
import com.redesblockchain.modules.taxonomy.application.EtiquetaRequest;
import com.redesblockchain.modules.taxonomy.application.TaxonomiaDto;
import com.redesblockchain.modules.taxonomy.application.TaxonomyService;
import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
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

/**
 * API de categorias y etiquetas. Crear y editar lo puede hacer un EDITOR; borrar,
 * solo un ADMIN, porque afecta a los articulos que las llevan.
 */
@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
@Validated
@Tag(name = "Taxonomía")
public class TaxonomiaApiController {

    private final TaxonomyService taxonomia;

    public TaxonomiaApiController(TaxonomyService taxonomia) {
        this.taxonomia = taxonomia;
    }

    @GetMapping("/categorias")
    @Operation(summary = "Listar las categorías")
    public List<TaxonomiaDto> categorias() {
        return taxonomia.categorias();
    }

    @PostMapping("/categorias")
    @Operation(summary = "Crear una categoría")
    public ResponseEntity<TaxonomiaDto> crearCategoria(@Valid @RequestBody CategoriaRequest datos,
                                                        @AuthenticationPrincipal UsuarioAutenticado actor) {
        TaxonomiaDto creada = taxonomia.crearCategoria(datos, actor.getId());
        return ResponseEntity.created(ubicacion("/api/v1/categorias/{id}", creada.id())).body(creada);
    }

    @PutMapping("/categorias/{id}")
    @Operation(summary = "Editar una categoría")
    public TaxonomiaDto editarCategoria(@PathVariable @Positive Long id,
                                         @Valid @RequestBody CategoriaRequest datos,
                                         @AuthenticationPrincipal UsuarioAutenticado actor) {
        return taxonomia.editarCategoria(id, datos, actor.getId());
    }

    @DeleteMapping("/categorias/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar una categoría (solo ADMIN)",
            description = "Los artículos de la categoría se quedan sin categoría.")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable @Positive Long id,
                                                  @AuthenticationPrincipal UsuarioAutenticado actor) {
        taxonomia.eliminarCategoria(id, actor.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/etiquetas")
    @Operation(summary = "Listar las etiquetas")
    public List<TaxonomiaDto> etiquetas() {
        return taxonomia.etiquetas();
    }

    @PostMapping("/etiquetas")
    @Operation(summary = "Crear una etiqueta")
    public ResponseEntity<TaxonomiaDto> crearEtiqueta(@Valid @RequestBody EtiquetaRequest datos,
                                                      @AuthenticationPrincipal UsuarioAutenticado actor) {
        TaxonomiaDto creada = taxonomia.crearEtiqueta(datos, actor.getId());
        return ResponseEntity.created(ubicacion("/api/v1/etiquetas/{id}", creada.id())).body(creada);
    }

    @PutMapping("/etiquetas/{id}")
    @Operation(summary = "Editar una etiqueta")
    public TaxonomiaDto editarEtiqueta(@PathVariable @Positive Long id,
                                       @Valid @RequestBody EtiquetaRequest datos,
                                       @AuthenticationPrincipal UsuarioAutenticado actor) {
        return taxonomia.editarEtiqueta(id, datos, actor.getId());
    }

    @DeleteMapping("/etiquetas/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar una etiqueta (solo ADMIN)",
            description = "La etiqueta desaparece de los artículos que la llevaban.")
    public ResponseEntity<Void> eliminarEtiqueta(@PathVariable @Positive Long id,
                                                 @AuthenticationPrincipal UsuarioAutenticado actor) {
        taxonomia.eliminarEtiqueta(id, actor.getId());
        return ResponseEntity.noContent().build();
    }

    private static URI ubicacion(String plantilla, Long id) {
        return UriComponentsBuilder.fromPath(plantilla).buildAndExpand(id).toUri();
    }
}
