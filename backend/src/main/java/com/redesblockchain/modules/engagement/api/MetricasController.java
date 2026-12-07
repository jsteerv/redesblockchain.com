package com.redesblockchain.modules.engagement.api;

import com.redesblockchain.config.OpenApiConfig;
import com.redesblockchain.modules.engagement.application.ResumenVisitas;
import com.redesblockchain.modules.engagement.application.VisitasService;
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

/** Metricas propias del sitio: visitas por articulo y dia. Son agregados, sin datos personales. */
@RestController
@RequestMapping("/api/v1/metricas")
@PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
@Validated
@Tag(name = "Comunidad")
public class MetricasController {
    private final VisitasService visitas;

    public MetricasController(VisitasService visitas) {
        this.visitas = visitas;
    }

    @GetMapping("/visitas")
    @Operation(summary = "Visitas de los últimos días",
            description = "Total, serie diaria y los diez artículos más leídos del periodo. Los días van en UTC.")
    public ResumenVisitas visitas(
            @RequestParam(name = "dias", defaultValue = "30") @Min(1) @Max(VisitasService.DIAS_MAXIMOS) int dias) {
        return visitas.resumen(dias);
    }
}
