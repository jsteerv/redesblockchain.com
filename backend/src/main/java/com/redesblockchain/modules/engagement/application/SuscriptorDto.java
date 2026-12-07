package com.redesblockchain.modules.engagement.application;

import java.time.Instant;

/** Alta de newsletter tal como la devuelve la API del panel. */
public record SuscriptorDto(Long id, String correo, String estado, Instant createdAt) {
}
