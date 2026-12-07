package com.redesblockchain.modules.engagement.application;

import java.util.List;

/** Visitas de los ultimos dias: el total, la serie diaria y los articulos mas leidos. */
public record ResumenVisitas(int dias, long total, List<VisitaDiaria> porDia, List<VisitasArticulo> porArticulo) {
}
