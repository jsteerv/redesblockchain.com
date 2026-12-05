package com.redesblockchain.modules.content.application;

import java.time.Instant;

/** Datos de un articulo para listados y tarjetas. La fecha ya viene formateada en espanol. */
public record ArticleCard(String titulo, String slug, String resumen, String fecha,
                          String categoria, String categoriaSlug, Instant publicadoEn) {
}
