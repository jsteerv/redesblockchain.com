package com.redesblockchain.modules.search.application;

/** Resultado de la busqueda: la relevancia es la puntuacion de ts_rank. */
public record SearchResult(String titulo, String slug, String resumen, String fecha,
                           String categoria, double relevancia) {
}
