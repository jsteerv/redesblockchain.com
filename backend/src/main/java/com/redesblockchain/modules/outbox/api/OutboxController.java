package com.redesblockchain.modules.outbox.api;

import com.redesblockchain.config.OpenApiConfig;
import com.redesblockchain.modules.outbox.application.EventoDto;
import com.redesblockchain.modules.outbox.application.OutboxService;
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

import java.util.List;

/** Consulta de los eventos de dominio: solo el ADMIN, porque es una vista de operacion. */
@RestController
@RequestMapping("/api/v1/outbox")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
@Validated
@Tag(name = "Outbox")
public class OutboxController {

    private final OutboxService outbox;

    public OutboxController(OutboxService outbox) {
        this.outbox = outbox;
    }

    @GetMapping
    @Operation(summary = "Últimos eventos de dominio registrados",
            description = "Del más reciente al más antiguo. PENDIENTE: aún no entregado; "
                    + "PUBLICADO: entregado; FALLIDO: descartado tras varios intentos.")
    public List<EventoDto> ultimos(
            @RequestParam(name = "limite", defaultValue = "50") @Min(1) @Max(100) int limite) {
        return outbox.ultimos(limite);
    }
}
