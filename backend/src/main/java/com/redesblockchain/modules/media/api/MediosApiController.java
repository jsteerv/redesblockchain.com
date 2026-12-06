package com.redesblockchain.modules.media.api;

import com.redesblockchain.config.OpenApiConfig;
import com.redesblockchain.modules.media.application.MediaService;
import com.redesblockchain.modules.media.application.MedioDto;
import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import com.redesblockchain.shared.api.RespuestaPaginada;
import com.redesblockchain.shared.application.Paginacion;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

/** Consulta y subida de los medios del sitio. */
@RestController
@RequestMapping("/api/v1/medios")
@PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
@Validated
@Tag(name = "Medios")
public class MediosApiController {

    private final MediaService medios;

    public MediosApiController(MediaService medios) {
        this.medios = medios;
    }

    @GetMapping
    @Operation(summary = "Listar los medios registrados")
    public RespuestaPaginada<MedioDto> listar(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(Paginacion.TAMANO_MAXIMO) int size) {
        return RespuestaPaginada.de(medios.listar(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener los metadatos de un medio")
    public MedioDto obtener(@PathVariable @Positive Long id) {
        return medios.obtener(id);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir una imagen",
            description = "Admite PNG, JPEG y WebP de hasta 5 MB. El formato se comprueba en el contenido "
                    + "del archivo; el nombre con el que se guarda lo genera el servidor.")
    public ResponseEntity<MedioDto> subir(@RequestPart("archivo") MultipartFile archivo,
                                          @AuthenticationPrincipal UsuarioAutenticado actor) {
        MedioDto creado = medios.subir(archivo, actor.getId());
        URI ubicacion = UriComponentsBuilder.fromPath("/api/v1/medios/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }
}
