package com.redesblockchain.modules.users.infrastructure;

import com.redesblockchain.modules.users.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    /** El correo se guarda normalizado en minusculas (AppUser.normalizarEmail). */
    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRolesName(String nombreRol);
}
