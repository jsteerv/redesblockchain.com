package com.redesblockchain.modules.engagement.application;

import java.time.LocalDate;

/** Visitas de un dia, sumadas sobre todos los articulos. */
public record VisitaDiaria(LocalDate fecha, long visitas) {
}
