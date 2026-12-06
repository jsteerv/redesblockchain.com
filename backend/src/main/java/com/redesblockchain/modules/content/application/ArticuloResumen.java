package com.redesblockchain.modules.content.application;

import com.redesblockchain.modules.taxonomy.application.TaxonomiaDto;

import java.time.Instant;
import java.util.List;

/** Articulo para el listado del panel: todo menos el cuerpo en Markdown. */
public record ArticuloResumen(Long id, String title, String slug, String summary, String status,
                              TaxonomiaDto category, List<TaxonomiaDto> tags, Long authorId,
                              Instant publishedAt, Instant createdAt, Instant updatedAt, long version) {
}
