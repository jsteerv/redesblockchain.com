package com.redesblockchain.modules.content.api;

import com.redesblockchain.modules.content.application.PageDetail;
import com.redesblockchain.modules.content.application.PageService;
import com.redesblockchain.modules.content.application.SitemapService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PaginaController {

    private final PageService paginas;

    public PaginaController(PageService paginas) {
        this.paginas = paginas;
    }

    /** «Acerca de» es un enlace de primer nivel del menu, no una pagina mas. */
    @GetMapping("/" + SitemapService.SLUG_ACERCA_DE)
    public String acercaDe(Model model) {
        return mostrar(SitemapService.SLUG_ACERCA_DE, model);
    }

    @GetMapping("/paginas/{slug}")
    public String pagina(@PathVariable String slug, Model model) {
        return mostrar(slug, model);
    }

    private String mostrar(String slug, Model model) {
        PageDetail pagina = paginas.buscarPublicadaPorSlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Página no encontrada"));
        model.addAttribute("titulo", pagina.titulo() + " · Redes Blockchain");
        model.addAttribute("descripcion", "Presentación del autor y del proyecto Redes Blockchain.");
        model.addAttribute("pagina", pagina);
        return "paginas/detalle";
    }
}
