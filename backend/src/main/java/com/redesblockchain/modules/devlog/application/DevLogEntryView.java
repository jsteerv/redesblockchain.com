package com.redesblockchain.modules.devlog.application;

import java.util.List;

/** Entrada del DevLog para la vista: los pasos ya vienen en HTML. */
public record DevLogEntryView(String sesion, String fecha, String titulo, String resumen,
                              String pasosHtml, List<MetricChip> metricas) {
}
