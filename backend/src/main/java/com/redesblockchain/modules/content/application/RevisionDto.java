package com.redesblockchain.modules.content.application;

import java.time.Instant;

/** Una version del contenido de un articulo, tal como la devuelve la API. */
public record RevisionDto(Long id, Long articleId, String title, String contentMd, Long createdBy,
                          Instant createdAt) {
}
