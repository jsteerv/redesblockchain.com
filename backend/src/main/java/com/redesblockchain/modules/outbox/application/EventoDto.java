package com.redesblockchain.modules.outbox.application;

import java.time.Instant;
import java.util.Map;

/** Evento del outbox tal como lo devuelve la API de operacion. */
public record EventoDto(Long id, String aggregateType, Long aggregateId, String type, Map<String, Object> payload,
                        String status, int attempts, Instant createdAt, Instant publishedAt, String lastError) {
}
