package com.redesblockchain.modules.users.infrastructure;

import com.redesblockchain.modules.users.application.LimiteDeTasaExcedido;
import com.redesblockchain.modules.users.application.UsuarioService;
import com.redesblockchain.shared.web.LimitadorDeVentana;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

/**
 * Proveedor de autenticacion del login. Anade al de Spring Security las tres reglas
 * propias del panel: limite de tasa por IP, cuenta de fallos y reinicio al acertar.
 *
 * <p>El limite de tasa se comprueba antes que nada: una IP que lo supera no llega a
 * probar contrasenas, asi que no puede bloquear cuentas ajenas.
 */
public class AutenticacionProvider extends DaoAuthenticationProvider {

    private final UsuarioService usuarios;
    private final LimitadorDeVentana limitador;

    public AutenticacionProvider(UserDetailsService detalles, PasswordEncoder passwordEncoder,
                                 UsuarioService usuarios, LimitadorDeVentana limitador) {
        super(detalles);
        setPasswordEncoder(passwordEncoder);
        this.usuarios = usuarios;
        this.limitador = limitador;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String ip = ipDe(authentication);
        if (!limitador.permitido(ip)) {
            throw new LimiteDeTasaExcedido(limitador.esperaSegundos(ip));
        }
        try {
            Authentication autenticado = super.authenticate(authentication);
            usuarios.registrarExito(authentication.getName());
            return autenticado;
        } catch (BadCredentialsException ex) {
            // Cuenta el fallo tanto si la contrasena es incorrecta como si el correo no
            // existe: los dos llegan aqui como BadCredentialsException.
            limitador.registrar(ip);
            usuarios.registrarFallo(authentication.getName());
            throw ex;
        }
    }

    private static String ipDe(Authentication authentication) {
        return authentication.getDetails() instanceof WebAuthenticationDetails web
                ? web.getRemoteAddress()
                : "desconocida";
    }
}
