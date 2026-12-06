package com.redesblockchain.modules.users.infrastructure;

import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import com.redesblockchain.modules.users.domain.AppUser;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Clock;

/**
 * Carga el usuario que intenta iniciar sesion. Sustituye al usuario por defecto que
 * genera Spring Boot cuando no hay un UserDetailsService propio.
 */
@Service
public class DetallesUsuarioService implements UserDetailsService {

    private final AppUserRepository usuarios;
    private final Clock clock;

    public DetallesUsuarioService(AppUserRepository usuarios, Clock clock) {
        this.usuarios = usuarios;
        this.clock = clock;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String normalizado = AppUser.normalizarEmail(email);
        AppUser usuario = usuarios.findByEmail(normalizado)
                .orElseThrow(() -> new UsernameNotFoundException("No existe el usuario " + normalizado));
        return UsuarioAutenticado.de(usuario, clock.instant());
    }
}
