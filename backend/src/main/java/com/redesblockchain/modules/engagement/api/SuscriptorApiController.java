package com.redesblockchain.modules.engagement.api;

import com.redesblockchain.config.OpenApiConfig;
import com.redesblockchain.modules.engagement.application.NewsletterService;
import com.redesblockchain.modules.engagement.application.SuscriptorDto;
import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import com.redesblockchain.shared.api.RespuestaPaginada;
import com.redesblockchain.shared.application.Paginacion;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Altas de newsletter: listado y baja. Solo el ADMIN: contienen correos de visitantes. */
@RestController
@RequestMapping("/api/v1/suscriptores")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
@Validated
@Tag(name = "Comunidad")
public class SuscriptorApiController {
    private final NewsletterService newsletter;

    public SuscriptorApiController(NewsletterService newsletter) {
        this.newsletter = newsletter;
    }

    @GetMapping
    @Operation(summary = "Listar las altas de newsletter")
    public RespuestaPaginada<SuscriptorDto> listar(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(Paginacion.TAMANO_MAXIMO) int size) {
        return RespuestaPaginada.de(newsletter.listar(page, size));
    }

    @PostMapping("/{id}/baja")
    @Operation(summary = "Dar de baja un correo: el registro se conserva")
    public SuscriptorDto darDeBaja(@PathVariable @Positive Long id,
                                   @AuthenticationPrincipal UsuarioAutenticado actor) {
        return newsletter.darDeBaja(id, actor.getId());
    }
}
