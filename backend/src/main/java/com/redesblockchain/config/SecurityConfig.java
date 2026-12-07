package com.redesblockchain.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redesblockchain.modules.users.application.UsuarioService;
import com.redesblockchain.modules.users.infrastructure.AutenticacionFailureHandler;
import com.redesblockchain.modules.users.infrastructure.AutenticacionProvider;
import com.redesblockchain.modules.users.infrastructure.DetallesUsuarioService;
import com.redesblockchain.modules.users.domain.PoliticaDeAcceso;
import com.redesblockchain.modules.users.infrastructure.ManejadorCsrfSpa;
import com.redesblockchain.shared.api.ManejadorSeguridadProblemDetail;
import com.redesblockchain.shared.web.LimitadorDeVentana;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.access.RequestMatcherDelegatingAccessDeniedHandler;
import org.springframework.security.web.authentication.DelegatingAuthenticationEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.time.Clock;
import java.util.LinkedHashMap;

/**
 * Sesion con cookie HttpOnly, CSRF activo y dos roles: ADMIN y EDITOR.
 * El sitio publico es de lectura; el panel y la API exigen autenticacion.
 *
 * <p>La autorizacion se comprueba dos veces y en el servidor: en esta cadena de filtros
 * (por ruta) y en cada controlador con {@code @PreAuthorize} (por operacion).
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /** Coste de bcrypt. ESTANDARES §9 exige 12 o mas; el valor por defecto de Spring es 10. */
    private static final int COSTE_BCRYPT = 12;

    private static final String RUTA_LOGIN = "/admin/login";

    /**
     * Politica de seguridad del contenido. Las plantillas y la SPA no llevan estilos ni
     * scripts en linea, asi que no hace falta 'unsafe-inline'. El formulario y el marco
     * se cierran a otros origenes.
     */
    private static final String CSP = "default-src 'self'; img-src 'self'; style-src 'self'; "
            + "script-src 'self'; object-src 'none'; base-uri 'self'; form-action 'self'; "
            + "frame-ancestors 'none'";

    /** APIs del navegador que el sitio no usa. */
    private static final String PERMISSIONS_POLICY =
            "camera=(), microphone=(), geolocation=(), payment=()";

    private static final String[] RUTAS_PUBLICAS = {
            "/", "/articulos/**", "/categorias/**", "/etiquetas/**", "/glosario", "/devlog",
            "/acerca-de", "/paginas/**", "/buscar", "/contacto", "/newsletter", "/sitemap.xml", "/robots.txt",
            "/css/**", "/js/**", "/img/**", "/favicon.svg", "/admin/assets/**",
            // El index.html de la SPA es publico: las rutas del panel reenvian a el, y el
            // filtro de autorizacion tambien se aplica al reenvio. Sin esto, /admin/login
            // sin sesion se redirige a si mismo en un bucle. La SPA no lleva datos: los
            // pide a la API, que si exige sesion.
            "/admin/index.html"};

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(COSTE_BCRYPT);
    }

    /**
     * Un unico proveedor: el del login con limite de tasa y bloqueo. Al existir un
     * AuthenticationManager propio, Spring Boot deja de crear el usuario por defecto.
     */
    /** Limite de tasa del login: los fallos por IP y la ventana los fija PoliticaDeAcceso. */
    @Bean
    public LimitadorDeVentana limitadorDeLogin(Clock clock) {
        return new LimitadorDeVentana(PoliticaDeAcceso.MAX_FALLOS_POR_IP, PoliticaDeAcceso.VENTANA_LIMITE_TASA,
                clock);
    }

    @Bean
    public AuthenticationManager authenticationManager(DetallesUsuarioService detalles,
                                                       PasswordEncoder passwordEncoder,
                                                       UsuarioService usuarios,
                                                       LimitadorDeVentana limitador) {
        return new ProviderManager(new AutenticacionProvider(detalles, passwordEncoder, usuarios, limitador));
    }

    @Bean
    public ManejadorSeguridadProblemDetail manejadorDeSeguridad(ObjectMapper mapper) {
        return new ManejadorSeguridadProblemDetail(mapper);
    }

    @Bean
    public AutenticacionFailureHandler fallosDeAutenticacion(ObjectMapper mapper) {
        return new AutenticacionFailureHandler(mapper);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           AuthenticationManager authenticationManager,
                                           ManejadorSeguridadProblemDetail manejador,
                                           AutenticacionFailureHandler fallos) throws Exception {
        // Sin sesion: la API responde 401 con el formato de error del proyecto y el
        // navegador se redirige al formulario de login.
        LinkedHashMap<RequestMatcher, AuthenticationEntryPoint> sinSesion = new LinkedHashMap<>();
        sinSesion.put(new AntPathRequestMatcher("/api/**"), manejador);
        sinSesion.put(AnyRequestMatcher.INSTANCE, new LoginUrlAuthenticationEntryPoint(RUTA_LOGIN));
        // Sin permiso (incluido el CSRF, que Spring Security trata como un acceso denegado
        // mas): igual, 403 con ProblemDetail en la API y pagina de error en el navegador.
        LinkedHashMap<RequestMatcher, AccessDeniedHandler> sinPermiso = new LinkedHashMap<>();
        sinPermiso.put(new AntPathRequestMatcher("/api/**"), manejador);
        sinPermiso.put(AnyRequestMatcher.INSTANCE, new AccessDeniedHandlerImpl());
        http
            .authenticationManager(authenticationManager)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(RUTAS_PUBLICAS).permitAll()
                // El login y el token CSRF son lo unico de la API que no exige sesion.
                .requestMatchers("/api/v1/auth/csrf", "/api/v1/auth/login", "/admin/login").permitAll()
                // El health check del contenedor y las sondas lo necesitan sin sesion.
                // Caddy bloquea /actuator/* desde fuera.
                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                // El resto de Actuator y la documentacion de la API son solo del ADMIN.
                .requestMatchers("/actuator/**", "/api-docs", "/api-docs/**",
                                 "/swagger-ui/**", "/v3/api-docs/**").hasRole("ADMIN")
                // Cambiar la propia contrasena no es una operacion de administracion.
                .requestMatchers(HttpMethod.PUT, "/api/v1/usuarios/*/password").authenticated()
                .requestMatchers("/api/v1/usuarios/**", "/api/v1/auditoria/**", "/api/v1/outbox/**",
                                 "/api/v1/savings/**", "/api/v1/contactos/**", "/api/v1/suscriptores/**")
                .hasRole("ADMIN")
                .requestMatchers("/api/**").authenticated()
                .requestMatchers("/admin/**").hasAnyRole("ADMIN", "EDITOR")
                // El sitio publico es de solo lectura: cualquier GET que no exista devuelve 404
                // (su pagina de error) en lugar de redirigir al login del panel.
                .requestMatchers(HttpMethod.GET, "/**").permitAll()
                .anyRequest().authenticated())
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(new DelegatingAuthenticationEntryPoint(sinSesion))
                .accessDeniedHandler(new RequestMatcherDelegatingAccessDeniedHandler(
                        sinPermiso, new AccessDeniedHandlerImpl())))
            .formLogin(form -> form
                .loginPage(RUTA_LOGIN)
                .loginProcessingUrl("/api/v1/auth/login")
                .defaultSuccessUrl("/admin", true)
                .failureHandler(fallos))
            .logout(logout -> logout
                .logoutUrl("/api/v1/auth/logout")
                .logoutSuccessUrl("/admin/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("RBCSESSION"))
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                // La SPA lee el token de la cookie y lo envia en la cabecera: el manejador
                // por defecto solo acepta el token enmascarado y rechazaria todas sus peticiones.
                .csrfTokenRequestHandler(new ManejadorCsrfSpa()))
            .headers(headers -> headers
                .frameOptions(frame -> frame.deny())
                .contentSecurityPolicy(csp -> csp.policyDirectives(CSP))
                .permissionsPolicy(permisos -> permisos.policy(PERMISSIONS_POLICY)))
            .sessionManagement(session -> session
                .sessionFixation(fixation -> fixation.changeSessionId()));
        return http.build();
    }
}
