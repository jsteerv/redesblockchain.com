package com.redesblockchain.modules.search.api;

import com.redesblockchain.modules.search.application.SearchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BuscarController {

    private final SearchService busqueda;

    public BuscarController(SearchService busqueda) {
        this.busqueda = busqueda;
    }

    @GetMapping("/buscar")
    public String buscar(@RequestParam(name = "q", required = false) String consulta,
                         @RequestParam(name = "page", defaultValue = "0") int pagina, Model model) {
        String texto = consulta == null ? "" : consulta.strip();
        model.addAttribute("titulo", "Buscar · Redes Blockchain");
        model.addAttribute("descripcion", "Búsqueda de texto completo en los artículos de Redes Blockchain.");
        model.addAttribute("consulta", texto);
        if (!texto.isEmpty()) {
            model.addAttribute("pagina", busqueda.buscar(texto, pagina));
        }
        return "buscar";
    }
}
