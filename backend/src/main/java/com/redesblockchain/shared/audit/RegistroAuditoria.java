package com.redesblockchain.shared.audit;

import java.time.Instant;
import java.util.Map;

/** Rastro de auditoria tal como lo devuelve la API. */
public record RegistroAuditoria(Long id, Long actorId, String action, String entityType, Long entityId,
                                Map<String, Object> before, Map<String, Object> after, Instant createdAt) {
}
