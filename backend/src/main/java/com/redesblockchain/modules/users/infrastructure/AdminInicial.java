package com.redesblockchain.modules.users.infrastructure;

import com.redesblockchain.modules.users.application.UsuarioService;
import com.redesblockchain.modules.users.domain.PoliticaDeAcceso;
import com.redesblockchain.modules.users.domain.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Crea el primer ADMIN al arrancar, con las credenciales del entorno, si todavia no
 * existe ninguno. No hay correo de recuperacion: sin este usuario nadie podria entrar.
 */
@Component
public class AdminInicial implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(AdminInicial.class);

    private final UsuarioService usuarios;
    private final String email;
    private final String password;

    public AdminInicial(UsuarioService usuarios,
                        @Value("${app.admin.email}") String email,
                        @Value("${app.admin.password}") String password) {
        this.usuarios = usuarios;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (password == null || password.isBlank()) {
            LOG.warn("No hay ADMIN y ADMIN_PASSWORD esta vacio: no se crea ningun usuario. "
                    + "Define ADMIN_PASSWORD y reinicia para poder entrar al panel.");
            return;
        }
        if (usuarios.existeAdministrador()) {
            return;
        }
        usuarios.crear(email, "Administrador", password, Set.of(Role.ADMIN), null);
        // Sin el correo en el log: los logs no llevan datos personales.
        LOG.info("Administrador inicial creado");
        if (password.length() < PoliticaDeAcceso.LONGITUD_MINIMA_PASSWORD) {
            LOG.warn("La contrasena del administrador inicial es mas corta de lo recomendado "
                    + "({} caracteres). Cambiala desde la API.", PoliticaDeAcceso.LONGITUD_MINIMA_PASSWORD);
        }
    }
}
