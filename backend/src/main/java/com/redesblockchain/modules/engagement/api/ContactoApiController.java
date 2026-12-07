package com.redesblockchain.modules.engagement.api;

import com.redesblockchain.config.OpenApiConfig;
import com.redesblockchain.modules.engagement.application.ContactoDto;
import com.redesblockchain.modules.engagement.application.ContactoService;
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

/**
 * Mensajes de contacto: lectura y moderacion. Solo el ADMIN: contienen datos personales
 * de quien escribio.
 */
@RestController
@RequestMapping("/api/v1/contactos")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
@Validated
@Tag(name = "Comunidad")
public class ContactoApiController {
    private final ContactoService contactos;

    public ContactoApiController(ContactoService contactos) {
        this.contactos = contactos;
    }

    @GetMapping
    @Operation(summary = "Listar los mensajes de contacto",
            description = "Con bandeja=true (por defecto) solo los que no están archivados, del más reciente "
                    + "al más antiguo.")
    public RespuestaPaginada<ContactoDto> listar(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(Paginacion.TAMANO_MAXIMO) int size,
            @RequestParam(name = "bandeja", defaultValue = "true") boolean bandeja) {
        return RespuestaPaginada.de(contactos.listar(page, size, bandeja));
    }

    @PostMapping("/{id}/leer")
    @Operation(summary = "Marcar un mensaje como leído")
    public ContactoDto leer(@PathVariable @Positive Long id,
                            @AuthenticationPrincipal UsuarioAutenticado actor) {
        return contactos.marcarLeido(id, actor.getId());
    }

    @PostMapping("/{id}/archivar")
    @Operation(summary = "Archivar un mensaje: sale de la bandeja, no se borra")
    public ContactoDto archivar(@PathVariable @Positive Long id,
                                @AuthenticationPrincipal UsuarioAutenticado actor) {
        return contactos.archivar(id, actor.getId());
    }
}
