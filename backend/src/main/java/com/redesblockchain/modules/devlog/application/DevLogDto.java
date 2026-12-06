package com.redesblockchain.modules.devlog.application;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

/** Entrada del DevLog tal como la devuelve la API del panel: los pasos van en Markdown. */
public record DevLogDto(Long id, String sessionCode, LocalDate executedOn, String title, String summary,
                        String stepsMd, Map<String, Object> metrics, String status,
                        Instant createdAt, Instant updatedAt) {
}
