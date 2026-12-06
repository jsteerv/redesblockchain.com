package com.redesblockchain.modules.users.application;

import com.redesblockchain.modules.users.domain.AppUser;
import com.redesblockchain.modules.users.domain.Role;
import com.redesblockchain.modules.users.infrastructure.AppUserRepository;
import com.redesblockchain.modules.users.infrastructure.RoleRepository;
import com.redesblockchain.shared.audit.AuditService;
import com.redesblockchain.shared.domain.Conflicto;
import com.redesblockchain.shared.domain.RecursoNoEncontrado;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/** Casos de uso del modulo users. La transaccion vive aqui, no en el repositorio. */
@Service
public class UsuarioService {

    private static final String ENTIDAD = "app_user";

    private final AppUserRepository usuarios;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditoria;
    private final Clock clock;

    public UsuarioService(AppUserRepository usuarios, RoleRepository roles, PasswordEncoder passwordEncoder,
                          AuditService auditoria, Clock clock) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
        this.auditoria = auditoria;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResumen> listar() {
        return usuarios.findAll(Sort.by("email")).stream().map(UsuarioService::resumen).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResumen obtener(Long id) {
        return usuarios.findById(id).map(UsuarioService::resumen)
                .orElseThrow(() -> new RecursoNoEncontrado("usuario", String.valueOf(id)));
    }

    @Transactional(readOnly = true)
    public boolean existeAdministrador() {
        return usuarios.existsByRolesName(Role.ADMIN);
    }

    /**
     * @param actorId usuario que ejecuta el alta; null cuando lo hace el sistema al arrancar
     */
    @Transactional
    public UsuarioResumen crear(String email, String displayName, String password,
                                Set<String> nombresRoles, Long actorId) {
        String normalizado = AppUser.normalizarEmail(email);
        if (usuarios.existsByEmail(normalizado)) {
            throw new Conflicto("EMAIL_DUPLICADO", "Ya existe un usuario con el correo " + normalizado);
        }
        AppUser usuario = new AppUser(normalizado, passwordEncoder.encode(password), displayName, clock.instant());
        usuario.asignarRoles(rolesPorNombre(nombresRoles));
        AppUser guardado = usuarios.save(usuario);
        UsuarioResumen resumen = resumen(guardado);
        auditoria.registrar(actorId, "USER_CREATED", ENTIDAD, guardado.getId(), null, resumen);
        return resumen;
    }

    /**
     * Cambia la contrasena de un usuario. Un ADMIN puede cambiar la de cualquiera; el resto
     * solo la suya, y tiene que demostrar que conoce la actual.
     */
    @Transactional
    public void cambiarPassword(Long actorId, boolean actorEsAdmin, Long objetivoId,
                                String actual, String nueva) {
        AppUser objetivo = usuarios.findById(objetivoId)
                .orElseThrow(() -> new RecursoNoEncontrado("usuario", String.valueOf(objetivoId)));
        if (!actorEsAdmin && !passwordEncoder.matches(actual, objetivo.getPasswordHash())) {
            throw new IllegalArgumentException("La contrasena actual no es correcta");
        }
        objetivo.cambiarPassword(passwordEncoder.encode(nueva), clock.instant());
        auditoria.registrar(actorId, "USER_PASSWORD_CHANGED", ENTIDAD, objetivoId, null, null);
    }

    /** Suma un intento fallido a la cuenta, si existe. No revela si el correo esta registrado. */
    @Transactional
    public void registrarFallo(String email) {
        usuarios.findByEmail(AppUser.normalizarEmail(email))
                .ifPresent(usuario -> usuario.registrarFallo(clock.instant()));
    }

    @Transactional
    public void registrarExito(String email) {
        usuarios.findByEmail(AppUser.normalizarEmail(email))
                .ifPresent(usuario -> usuario.registrarExito(clock.instant()));
    }

    private Collection<Role> rolesPorNombre(Set<String> nombres) {
        List<Role> encontrados = roles.findByNameIn(nombres);
        if (encontrados.size() != nombres.size()) {
            throw new IllegalArgumentException("Alguno de los roles no existe: " + nombres);
        }
        return encontrados;
    }

    private static UsuarioResumen resumen(AppUser usuario) {
        return new UsuarioResumen(usuario.getId(), usuario.getEmail(), usuario.getDisplayName(),
                usuario.getRoles().stream().map(Role::getName).sorted().toList(), usuario.getCreatedAt());
    }
}
