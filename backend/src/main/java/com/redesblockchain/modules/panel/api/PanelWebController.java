package com.redesblockchain.modules.panel.api;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Rutas de la SPA del panel. Cada una devuelve su index.html, que es quien enruta en el
 * cliente; sin esto, un enlace directo a /admin/articulos/5 daria un 404.
 */
@Controller
public class PanelWebController {

    @GetMapping({"/admin", "/admin/login", "/admin/articulos", "/admin/articulos/nuevo",
            "/admin/articulos/{id:\\d+}", "/admin/medios"})
    public String panel() {
        return "forward:/admin/index.html";
    }
}
