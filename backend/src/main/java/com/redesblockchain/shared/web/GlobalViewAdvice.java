package com.redesblockchain.shared.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Atributos que todas las vistas necesitan: URL base, URL canonica de la pagina
 * actual y la entrada del menu que esta activa.
 */
@ControllerAdvice
public class GlobalViewAdvice {

    private final String baseUrl;

    public GlobalViewAdvice(@Value("${app.base-url}") String baseUrl) {
        // Sin barra final: las URL se componen concatenando la ruta, que empieza por "/".
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @ModelAttribute("baseUrl")
    public String baseUrl() {
        return baseUrl;
    }

    @ModelAttribute("canonical")
    public String canonical(HttpServletRequest peticion) {
        return baseUrl + peticion.getRequestURI();
    }

    /** Ruta actual (sin la URL base): la paginacion la usa para construir sus enlaces. */
    @ModelAttribute("uriActual")
    public String uriActual(HttpServletRequest peticion) {
        return peticion.getRequestURI();
    }

    @ModelAttribute("menuActivo")
    public String menuActivo(HttpServletRequest peticion) {
        String uri = peticion.getRequestURI();
        if (uri.startsWith("/articulos") || uri.startsWith("/categorias") || uri.startsWith("/etiquetas")) {
            return "articulos";
        }
        if (uri.startsWith("/glosario")) {
            return "glosario";
        }
        if (uri.startsWith("/devlog")) {
            return "devlog";
        }
        if (uri.startsWith("/acerca-de") || uri.startsWith("/paginas")) {
            return "acerca-de";
        }
        return "";
    }
}
