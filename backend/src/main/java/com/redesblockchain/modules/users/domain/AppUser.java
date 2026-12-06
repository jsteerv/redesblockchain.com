package com.redesblockchain.modules.users.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Usuario del panel. Guarda el hash de la contrasena (nunca la contrasena) y el estado
 * del bloqueo temporal por exceso de intentos fallidos.
 */
@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 200)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "display_name", nullable = false, length = 120)
    private String displayName;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Los roles se cargan siempre: el usuario se lee al iniciar sesion, fuera de la
     * transaccion del repositorio, y con carga perezosa fallaria al pedir las autoridades.
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new LinkedHashSet<>();

    protected AppUser() {
        // Requerido por JPA.
    }

    public AppUser(String email, String passwordHash, String displayName, Instant ahora) {
        this.email = normalizarEmail(email);
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.createdAt = ahora;
        this.updatedAt = ahora;
    }

    /** El correo no distingue mayusculas: se guarda siempre en minusculas. */
    public static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public boolean estaBloqueado(Instant ahora) {
        return lockedUntil != null && lockedUntil.isAfter(ahora);
    }

    /**
     * Suma un intento fallido y bloquea la cuenta al llegar al maximo. Si el bloqueo
     * anterior ya expiro, la cuenta vuelve a empezar con el contador a cero.
     */
    public void registrarFallo(Instant ahora) {
        if (lockedUntil != null && !lockedUntil.isAfter(ahora)) {
            failedAttempts = 0;
            lockedUntil = null;
        }
        failedAttempts++;
        updatedAt = ahora;
        if (failedAttempts >= PoliticaDeAcceso.MAX_INTENTOS_FALLIDOS) {
            lockedUntil = ahora.plus(PoliticaDeAcceso.DURACION_BLOQUEO);
        }
    }

    public void registrarExito(Instant ahora) {
        failedAttempts = 0;
        lockedUntil = null;
        updatedAt = ahora;
    }

    public void cambiarPassword(String nuevoHash, Instant ahora) {
        this.passwordHash = nuevoHash;
        this.updatedAt = ahora;
    }

    public void asignarRoles(Collection<Role> nuevos) {
        roles.clear();
        roles.addAll(nuevos);
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public Instant getLockedUntil() {
        return lockedUntil;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Set<Role> getRoles() {
        return roles;
    }
}
