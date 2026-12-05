package com.redesblockchain.modules.devlog.api;

import com.redesblockchain.modules.devlog.application.DevLogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DevLogController {

    private final DevLogService devlog;

    public DevLogController(DevLogService devlog) {
        this.devlog = devlog;
    }

    @GetMapping("/devlog")
    public String devlog(Model model) {
        model.addAttribute("titulo", "DevLog · Redes Blockchain");
        model.addAttribute("descripcion", "Cómo se construyó este sitio, sesión a sesión.");
        model.addAttribute("entradas", devlog.listarPublicadas());
        return "devlog";
    }
}
