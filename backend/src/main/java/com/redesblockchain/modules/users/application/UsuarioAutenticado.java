package com.redesblockchain.modules.users.application;

import com.redesblockchain.modules.users.domain.AppUser;
import com.redesblockchain.modules.users.domain.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

/**
 * Usuario de la sesion. Es el objeto que Spring Security guarda en el contexto de
 * seguridad y del que los controladores sacan el identificador para la auditoria.
 */
public final class UsuarioAutenticado implements UserDetails {

    private final Long id;
    private final String email;
    private final String displayName;
    private final String passwordHash;
    private final List<String> roles;
    private final boolean bloqueado;

    public UsuarioAutenticado(Long id, String email, String displayName, String passwordHash,
                              List<String> roles, boolean bloqueado) {
        this.id = id;
        this.email = email;
        this.displayName = displayName;
        this.passwordHash = passwordHash;
        this.roles = List.copyOf(roles);
        this.bloqueado = bloqueado;
    }

    /** El estado del bloqueo se calcula al cargar el usuario, con el reloj inyectado. */
    public static UsuarioAutenticado de(AppUser usuario, Instant ahora) {
        return new UsuarioAutenticado(usuario.getId(), usuario.getEmail(), usuario.getDisplayName(),
                usuario.getPasswordHash(), usuario.getRoles().stream().map(Role::getName).toList(),
                usuario.estaBloqueado(ahora));
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<String> getRoles() {
        return roles;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream().map(rol -> new SimpleGrantedAuthority("ROLE_" + rol)).toList();
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    /**
     * Spring Security consulta este metodo antes de validar la contrasena y rechaza el
     * login con LockedException si la cuenta esta bloqueada.
     */
    @Override
    public boolean isAccountNonLocked() {
        return !bloqueado;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
