package com.redesblockchain.modules.content.api;

import com.redesblockchain.modules.content.application.ArticleDetail;
import com.redesblockchain.modules.engagement.application.VisitasService;
import jakarta.servlet.http.HttpServletRequest;
import com.redesblockchain.modules.content.application.ArticleService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/articulos")
public class ArticuloController {

    private final ArticleService articulos;
    private final VisitasService visitas;

    public ArticuloController(ArticleService articulos, VisitasService visitas) {
        this.articulos = articulos;
        this.visitas = visitas;
    }

    @GetMapping
    public String listar(@RequestParam(name = "page", defaultValue = "0") int pagina, Model model) {
        model.addAttribute("titulo", "Artículos · Redes Blockchain");
        model.addAttribute("descripcion", "Todos los artículos sobre redes blockchain: protocolos, infraestructura, seguridad y regulación.");
        model.addAttribute("eyebrow", "Archivo");
        model.addAttribute("encabezado", "Artículos");
        model.addAttribute("pagina", articulos.listarPublicados(pagina));
        return "articulos/lista";
    }

    @GetMapping("/{slug}")
    public String detalle(@PathVariable String slug, Model model, HttpServletRequest peticion) {
        ArticleDetail articulo = articulos.buscarPublicadoPorSlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artículo no encontrado"));
        // Solo se cuenta la visita de un articulo publicado: esta ruta no sirve borradores.
        visitas.registrar(articulo.id(), peticion.getRemoteAddr(), peticion.getHeader("User-Agent"),
                peticion.getUserPrincipal() != null);
        model.addAttribute("titulo", articulo.titulo() + " · Redes Blockchain");
        model.addAttribute("descripcion", articulo.resumen());
        model.addAttribute("tipoOg", "article");
        model.addAttribute("articulo", articulo);
        return "articulos/detalle";
    }
}
