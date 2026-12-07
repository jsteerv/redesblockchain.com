package com.redesblockchain.modules.engagement.application;

import java.time.Instant;

/** Mensaje de contacto tal como lo devuelve la API del panel. */
public record ContactoDto(Long id, String nombre, String correo, String asunto, String cuerpo,
                          boolean leido, boolean archivado, Instant createdAt) {
}
