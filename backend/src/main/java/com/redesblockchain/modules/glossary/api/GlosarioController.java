package com.redesblockchain.modules.glossary.api;

import com.redesblockchain.modules.glossary.application.GlossaryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GlosarioController {

    private final GlossaryService glosario;

    public GlosarioController(GlossaryService glosario) {
        this.glosario = glosario;
    }

    @GetMapping("/glosario")
    public String glosario(Model model) {
        model.addAttribute("titulo", "Glosario · Redes Blockchain");
        model.addAttribute("descripcion", "Términos de blockchain y finanzas descentralizadas, explicados de forma breve.");
        model.addAttribute("terminos", glosario.listar());
        return "glosario";
    }
}
