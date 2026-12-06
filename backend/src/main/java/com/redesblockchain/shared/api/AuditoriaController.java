package com.redesblockchain.shared.api;

import com.redesblockchain.shared.audit.AuditService;
import com.redesblockchain.shared.audit.RegistroAuditoria;
import com.redesblockchain.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consulta del registro de auditoria. Solo el ADMIN: es el historial de quien hizo que.
 */
@RestController
@RequestMapping("/api/v1/auditoria")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
@Validated
@Tag(name = "Auditoría")
public class AuditoriaController {

    private final AuditService auditoria;

    public AuditoriaController(AuditService auditoria) {
        this.auditoria = auditoria;
    }

    @GetMapping
    @Operation(summary = "Listar el registro de auditoría, de la acción más reciente a la más antigua")
    public RespuestaPaginada<RegistroAuditoria> listar(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return RespuestaPaginada.de(auditoria.listar(page, size));
    }
}
