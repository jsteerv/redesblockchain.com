package com.redesblockchain.modules.outbox.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;

/**
 * Evento de dominio guardado en la misma transaccion que el cambio que lo origina.
 * El dispatcher lo entrega despues y lo marca como publicado; si la entrega falla,
 * cuenta el intento y lo descarta al llegar al maximo.
 *
 * <p>Asi se consigue mensajeria sin broker: o se guarda el cambio y su evento, o ninguno.
 */
@Entity
@Table(name = "outbox_event")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "aggregate_type", nullable = false, length = 60)
    private String aggregateType;

    @Column(name = "aggregate_id", nullable = false)
    private Long aggregateId;

    @Column(nullable = false, length = 80)
    private String type;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoEvento status;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "last_error", columnDefinition = "text")
    private String lastError;

    protected OutboxEvent() {
        // Requerido por JPA.
    }

    private OutboxEvent(EventoDominio evento, Map<String, Object> payload, Instant now) {
        this.aggregateType = evento.tipoAgregado();
        this.aggregateId = evento.idAgregado();
        this.type = evento.tipo();
        this.payload = payload;
        this.status = EstadoEvento.PENDIENTE;
        this.attempts = 0;
        this.createdAt = now;
    }

    public static OutboxEvent pendiente(EventoDominio evento, Map<String, Object> payload, Instant now) {
        return new OutboxEvent(evento, payload, now);
    }

    /** Reconstruye el evento para entregarselo a los manejadores. */
    public EventoDominio evento() {
        return new EventoDominio(aggregateType, aggregateId, type, payload);
    }

    public boolean pendiente() {
        return status == EstadoEvento.PENDIENTE;
    }

    public void marcarPublicado(Instant now) {
        this.status = EstadoEvento.PUBLICADO;
        this.publishedAt = now;
        this.lastError = null;
    }

    /**
     * Suma un intento fallido. Al llegar a {@code maxIntentos} el evento queda FALLIDO y
     * el dispatcher deja de intentarlo: un fallo permanente no puede bloquear la cola.
     */
    public void registrarFallo(String error, int maxIntentos) {
        this.attempts++;
        this.lastError = error;
        if (attempts >= maxIntentos) {
            this.status = EstadoEvento.FALLIDO;
        }
    }

    public Long getId() {
        return id;
    }

    public String getAggregateType() {
        return aggregateType;
    }

    public Long getAggregateId() {
        return aggregateId;
    }

    public String getType() {
        return type;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    public EstadoEvento getStatus() {
        return status;
    }

    public int getAttempts() {
        return attempts;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public String getLastError() {
        return lastError;
    }
}
