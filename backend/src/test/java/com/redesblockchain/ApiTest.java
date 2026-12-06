package com.redesblockchain;

import com.jayway.jsonpath.JsonPath;
import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import com.redesblockchain.modules.users.application.UsuarioService;
import com.redesblockchain.modules.users.domain.AppUser;
import com.redesblockchain.modules.users.domain.Role;
import com.redesblockchain.modules.users.infrastructure.AppUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

/**
 * Base de los tests de la API. Cada test corre en una transaccion que se revierte al
 * terminar: puede escribir en la base sin ensuciar el contenido de ejemplo.
 */
@Transactional
abstract class ApiTest extends IntegrationTest {

    static final String EDITOR_EMAIL = "editor@pruebas.local";
    static final String EDITOR_PASSWORD = "password-editor-de-pruebas";

    @Autowired
    protected AppUserRepository repositorioUsuarios;

    @Autowired
    protected UsuarioService usuarios;

    /** ADMIN que crea el arranque de la aplicacion. */
    protected AppUser admin() {
        return repositorioUsuarios.findByEmail(ADMIN_EMAIL).orElseThrow();
    }

    /** EDITOR real: su identificador es el que queda en la auditoria de lo que haga. */
    protected AppUser editor() {
        return repositorioUsuarios.findByEmail(EDITOR_EMAIL).orElseGet(() -> {
            usuarios.crear(EDITOR_EMAIL, "Editora", EDITOR_PASSWORD, Set.of(Role.EDITOR), admin().getId());
            return repositorioUsuarios.findByEmail(EDITOR_EMAIL).orElseThrow();
        });
    }

    /** Identificador del recurso que acaba de crear la peticion. */
    protected static Long idDe(MvcResult resultado) throws Exception {
        Number id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    protected RequestPostProcessor comoAdmin() {
        return user(UsuarioAutenticado.de(admin(), Instant.now()));
    }

    protected RequestPostProcessor comoEditor() {
        return user(UsuarioAutenticado.de(editor(), Instant.now()));
    }
}
