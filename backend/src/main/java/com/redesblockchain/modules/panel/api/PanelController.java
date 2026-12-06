package com.redesblockchain.modules.panel.api;

import com.redesblockchain.config.OpenApiConfig;
import com.redesblockchain.modules.panel.application.PanelService;
import com.redesblockchain.modules.panel.application.ResumenPanel;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Indicadores del dashboard del panel. */
@RestController
@RequestMapping("/api/v1/panel")
@PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
@Tag(name = "Panel")
public class PanelController {

    private final PanelService panel;

    public PanelController(PanelService panel) {
        this.panel = panel;
    }

    @GetMapping("/resumen")
    @Operation(summary = "Resumen del panel",
            description = "Artículos por estado, medios subidos, eventos del outbox por estado y los "
                    + "últimos artículos publicados.")
    public ResumenPanel resumen() {
        return panel.resumen();
    }
}
