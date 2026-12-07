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
        model.addAttribute("titulo", "Redes Blockchain · La red, explicada nodo a nodo");
        model.addAttribute("descripcion",
                "La red, explicada nodo a nodo. Artículos sobre protocolos, infraestructura, seguridad y regulación de las redes blockchain.");
        model.addAttribute("articulos", articulos.ultimosPublicados());
        return "portada";
    }
}
