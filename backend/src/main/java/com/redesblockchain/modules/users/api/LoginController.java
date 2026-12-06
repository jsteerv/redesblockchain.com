package com.redesblockchain.modules.users.api;

import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Paginas provisionales de acceso al panel. La SPA de React las sustituye en S3;
 * hasta entonces son lo minimo para poder entrar y salir en el navegador.
 */
@Controller
public class LoginController {

    @GetMapping("/admin/login")
    public String login() {
        return "admin/login";
    }

    @GetMapping("/admin")
    public String inicio(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("usuario", usuario);
        return "admin/inicio";
    }
}
