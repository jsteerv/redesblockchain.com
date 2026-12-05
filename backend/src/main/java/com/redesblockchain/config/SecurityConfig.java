package com.redesblockchain.config;

import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

/**
 * Sesion con cookie HttpOnly, CSRF activo y dos roles: ADMIN y EDITOR.
 * El sitio publico es de lectura; el panel exige autenticacion.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/articulos/**", "/categorias/**", "/etiquetas/**",
                                 "/glosario", "/devlog", "/acerca-de", "/paginas/**",
                                 "/buscar", "/sitemap.xml", "/robots.txt", "/api/v1/public/**",
                                 "/api/v1/auth/csrf",
                                 // El health check del contenedor y las sondas lo necesitan sin sesion.
                                 // Caddy bloquea /actuator/* desde fuera.
                                 "/actuator/health", "/actuator/health/**",
                                 "/css/**", "/js/**", "/img/**", "/favicon.svg", "/admin/assets/**").permitAll()
                .requestMatchers("/actuator/**", "/api/**").authenticated()
                .requestMatchers("/admin/**").hasAnyRole("ADMIN", "EDITOR")
                // El sitio publico es de solo lectura: cualquier GET que no exista devuelve 404
                // (su pagina de error) en lugar de redirigir al login del panel.
                .requestMatchers(HttpMethod.GET, "/**").permitAll()
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/admin/login")
                .loginProcessingUrl("/api/v1/auth/login")
                .defaultSuccessUrl("/admin", true)
                .failureUrl("/admin/login?error")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/api/v1/auth/logout")
                .logoutSuccessUrl("/admin/login")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID"))
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
            .headers(headers -> headers
                .frameOptions(frame -> frame.deny())
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives("default-src 'self'; img-src 'self' data:; "
                        + "style-src 'self' 'unsafe-inline'; script-src 'self'")))
            .sessionManagement(session -> session
                .sessionFixation(fixation -> fixation.changeSessionId()));
        return http.build();
    }
}
