package com.redesblockchain.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Contrato de la API del panel. La sesion es una cookie HttpOnly; las operaciones que
 * cambian estado exigen ademas la cabecera CSRF que devuelve /api/v1/auth/csrf.
 */
@Configuration
public class OpenApiConfig {

    public static final String ESQUEMA_SESION = "sesion";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API del panel · Redes Blockchain")
                        .version("v1")
                        .description("API de administración del sitio. Requiere sesión con cookie HttpOnly "
                                + "(roles ADMIN o EDITOR) y, en las operaciones que cambian estado, el token "
                                + "CSRF. La paginación empieza en page=0 y admite size hasta 100. "
                                + "Los errores siguen RFC 7807 con un código interno estable en el campo code."))
                .components(new Components().addSecuritySchemes(ESQUEMA_SESION,
                        new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE).name("RBCSESSION")));
    }
}
