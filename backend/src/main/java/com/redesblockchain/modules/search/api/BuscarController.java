package com.redesblockchain.modules.search.api;

import com.redesblockchain.modules.search.application.LimiteDeBusquedaExcedido;
import com.redesblockchain.modules.search.application.SearchService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class BuscarController {
    private final SearchService busqueda;

    public BuscarController(SearchService busqueda) {
        this.busqueda = busqueda;
    }

    @GetMapping("/buscar")
    public String buscar(@RequestParam(name = "q", required = false) String consulta,
                         @RequestParam(name = "page", defaultValue = "0") int pagina,
                         HttpServletRequest peticion, Model model) {
        String texto = consulta == null ? "" : consulta.strip();
        model.addAttribute("titulo", "Buscar · Redes Blockchain");
        model.addAttribute("descripcion", "Búsqueda de texto completo en los artículos de Redes Blockchain.");
        model.addAttribute("consulta", texto);
        if (!texto.isEmpty()) {
            try {
                model.addAttribute("pagina", busqueda.buscar(texto, pagina, peticion.getRemoteAddr()));
            } catch (LimiteDeBusquedaExcedido ex) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, ex.getMessage());
            }
        }
        return "buscar";
    }
}
