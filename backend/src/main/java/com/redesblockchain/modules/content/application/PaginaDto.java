package com.redesblockchain.modules.content.application;

import java.time.Instant;

/** Pagina fija del sitio tal como la devuelve la API del panel. */
public record PaginaDto(Long id, String title, String slug, String contentMd, String status,
                        Instant publishedAt, Instant updatedAt) {
}
