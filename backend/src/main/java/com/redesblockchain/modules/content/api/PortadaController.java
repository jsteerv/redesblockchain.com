package com.redesblockchain.modules.content.api;

import com.redesblockchain.modules.content.application.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PortadaController {

    private final ArticleService articulos;

    public PortadaController(ArticleService articulos) {
        this.articulos = articulos;
    }

    @GetMapping("/")
    public String portada(Model model) {
        model.addAttribute("titulo", "Redes Blockchain");
        model.addAttribute("descripcion",
                "Artículos sobre blockchain: protocolos, infraestructura, seguridad y regulación.");
        model.addAttribute("articulos", articulos.ultimosPublicados());
        return "portada";
    }
}
