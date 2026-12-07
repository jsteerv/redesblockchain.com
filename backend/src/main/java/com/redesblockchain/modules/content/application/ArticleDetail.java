package com.redesblockchain.modules.content.application;

import com.redesblockchain.modules.taxonomy.application.TaxonomiaView;

import java.util.List;

/** Articulo completo para la vista de detalle: el cuerpo ya viene en HTML. */
public record ArticleDetail(Long id, String titulo, String slug, String resumen, String cuerpoHtml,
                            String fecha, String categoria, String categoriaSlug,
                            List<TaxonomiaView> etiquetas) {
}
