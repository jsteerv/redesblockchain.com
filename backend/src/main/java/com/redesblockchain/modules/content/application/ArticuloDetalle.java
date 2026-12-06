package com.redesblockchain.modules.content.application;

import com.redesblockchain.modules.taxonomy.application.TaxonomiaDto;

import java.time.Instant;
import java.util.List;

/** Articulo completo para el panel: el cuerpo va en Markdown, sin renderizar. */
public record ArticuloDetalle(Long id, String title, String slug, String summary, String contentMd,
                              String status, TaxonomiaDto category, List<TaxonomiaDto> tags, Long authorId,
                              Instant publishedAt, Instant createdAt, Instant updatedAt, long version) {
}
