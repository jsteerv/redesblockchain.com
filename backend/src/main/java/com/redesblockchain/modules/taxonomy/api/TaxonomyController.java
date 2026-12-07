package com.redesblockchain.modules.taxonomy.api;

import com.redesblockchain.modules.content.application.ArticleService;
import com.redesblockchain.modules.taxonomy.application.TaxonomiaView;
import com.redesblockchain.modules.taxonomy.application.TaxonomyService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/**
 * Listados filtrados por categoria o etiqueta. Reutilizan la vista del listado
 * de articulos.
 */
@Controller
public class TaxonomyController {

    private final TaxonomyService taxonomia;
    private final ArticleService articulos;

    public TaxonomyController(TaxonomyService taxonomia, ArticleService articulos) {
        this.taxonomia = taxonomia;
        this.articulos = articulos;
    }

    @GetMapping("/categorias/{slug}")
    public String categoria(@PathVariable String slug,
                            @RequestParam(name = "page", defaultValue = "0") int pagina, Model model) {
        TaxonomiaView categoria = taxonomia.buscarCategoria(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
        model.addAttribute("titulo", categoria.nombre() + " · Redes Blockchain");
        model.addAttribute("descripcion", "Artículos de la categoría " + categoria.nombre() + ".");
        model.addAttribute("eyebrow", "Categoría");
        model.addAttribute("encabezado", categoria.nombre());
        model.addAttribute("pagina", articulos.listarPorCategoria(slug, pagina));
        return "articulos/lista";
    }

    @GetMapping("/etiquetas/{slug}")
    public String etiqueta(@PathVariable String slug,
                           @RequestParam(name = "page", defaultValue = "0") int pagina, Model model) {
        TaxonomiaView etiqueta = taxonomia.buscarEtiqueta(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Etiqueta no encontrada"));
        model.addAttribute("titulo", etiqueta.nombre() + " · Redes Blockchain");
        model.addAttribute("descripcion", "Artículos con la etiqueta " + etiqueta.nombre() + ".");
        model.addAttribute("eyebrow", "Etiqueta");
        model.addAttribute("encabezado", etiqueta.nombre());
        model.addAttribute("pagina", articulos.listarPorEtiqueta(slug, pagina));
        return "articulos/lista";
    }
}
