package com.redesblockchain.modules.users.application;

import java.time.Instant;
import java.util.List;

/** Usuario del panel tal como lo devuelve la API. Nunca incluye el hash de la contrasena. */
public record UsuarioResumen(Long id, String email, String displayName, List<String> roles, Instant createdAt) {
}
