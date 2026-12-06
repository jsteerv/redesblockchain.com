package com.redesblockchain.shared.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;

/**
 * Rastro de una accion del panel: quien la hizo, sobre que y como quedo el recurso.
 * Solo se anade; el rol de la aplicacion no puede modificar ni borrar (V6).
 *
 * <p>Inmutable para Hibernate: sin esta anotacion, tras insertar un rastro marca las
 * columnas JSON como sucias y emite un UPDATE al confirmar la transaccion, que la base
 * de datos rechaza. {@code AuditoriaSqlTest} lo comprueba mirando el SQL emitido.
 */
@Entity
@Table(name = "audit_log")
@Immutable
public class AuditEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Usuario que ejecuto la accion; null si fue el sistema (por ejemplo, el arranque). */
    @Column(name = "actor_id")
    private Long actorId;

    @Column(nullable = false, length = 60)
    private String action;

    @Column(name = "entity_type", nullable = false, length = 60)
    private String entityType;

    @Column(name = "entity_id")
    private Long entityId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "before_json", columnDefinition = "jsonb")
    private Map<String, Object> beforeJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "after_json", columnDefinition = "jsonb")
    private Map<String, Object> afterJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected AuditEntry() {
        // Requerido por JPA.
    }

    public AuditEntry(Long actorId, String action, String entityType, Long entityId,
                      Map<String, Object> beforeJson, Map<String, Object> afterJson, Instant createdAt) {
        this.actorId = actorId;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.beforeJson = beforeJson;
        this.afterJson = afterJson;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getActorId() {
        return actorId;
    }

    public String getAction() {
        return action;
    }

    public String getEntityType() {
        return entityType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public Map<String, Object> getBeforeJson() {
        return beforeJson;
    }

    public Map<String, Object> getAfterJson() {
        return afterJson;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
