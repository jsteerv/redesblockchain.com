package com.redesblockchain.modules.engagement.api;

import com.redesblockchain.modules.engagement.application.ContactoRequest;
import com.redesblockchain.modules.engagement.application.ContactoService;
import com.redesblockchain.modules.engagement.application.LimiteDeEnvioExcedido;
import com.redesblockchain.modules.engagement.application.NewsletterRequest;
import com.redesblockchain.modules.engagement.application.NewsletterService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Formularios publicos de contacto y de alta de newsletter. Son formularios HTML: se
 * envian, se validan en el servidor y se redirige a la misma pagina (patron
 * POST-Redirect-GET) para que recargar no vuelva a enviar el mensaje.
 */
@Controller
public class ContactoController {
    private final ContactoService contactos;
    private final NewsletterService newsletter;

    public ContactoController(ContactoService contactos, NewsletterService newsletter) {
        this.contactos = contactos;
        this.newsletter = newsletter;
    }

    @GetMapping("/contacto")
    public String formulario(@RequestParam(name = "enviado", defaultValue = "false") boolean enviado,
                             @RequestParam(name = "suscrito", defaultValue = "false") boolean suscrito,
                             Model model) {
        modelo(model);
        model.addAttribute("enviado", enviado);
        model.addAttribute("suscrito", suscrito);
        return "contacto";
    }

    @PostMapping("/contacto")
    public String enviar(@ModelAttribute("contacto") @Valid ContactoRequest datos, BindingResult errores,
                         HttpServletRequest peticion, HttpServletResponse respuesta, Model model) {
        modelo(model);
        if (errores.hasErrors()) {
            respuesta.setStatus(HttpStatus.BAD_REQUEST.value());
            return "contacto";
        }
        try {
            contactos.enviar(datos, peticion.getRemoteAddr());
        } catch (LimiteDeEnvioExcedido ex) {
            model.addAttribute("errorContacto", ex.getMessage());
            respuesta.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            return "contacto";
        }
        return "redirect:/contacto?enviado=1";
    }

    @PostMapping("/newsletter")
    public String suscribir(@ModelAttribute("newsletter") @Valid NewsletterRequest datos, BindingResult errores,
                            HttpServletRequest peticion, HttpServletResponse respuesta, Model model) {
        modelo(model);
        if (errores.hasErrors()) {
            respuesta.setStatus(HttpStatus.BAD_REQUEST.value());
            return "contacto";
        }
        try {
            newsletter.suscribir(datos, peticion.getRemoteAddr());
        } catch (LimiteDeEnvioExcedido ex) {
            model.addAttribute("errorNewsletter", ex.getMessage());
            respuesta.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            return "contacto";
        }
        return "redirect:/contacto?suscrito=1";
    }

    /** Lo que necesitan las dos vistas: el titulo y un formulario vacio para el que no se ha enviado. */
    private void modelo(Model model) {
        model.addAttribute("titulo", "Contacto · Redes Blockchain");
        model.addAttribute("descripcion", "Formulario de contacto y alta de newsletter de Redes Blockchain.");
        model.addAttribute("enviado", false);
        model.addAttribute("suscrito", false);
        if (!model.containsAttribute("contacto")) {
            model.addAttribute("contacto", new ContactoRequest(null, null, null, null, null));
        }
        if (!model.containsAttribute("newsletter")) {
            model.addAttribute("newsletter", new NewsletterRequest(null, null));
        }
    }
}
