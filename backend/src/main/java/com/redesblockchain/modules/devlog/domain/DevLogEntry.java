package com.redesblockchain.modules.devlog.domain;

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
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Entrada del DevLog: una por sesion de trabajo. El formato y las reglas de
 * escritura estan en docs/CONTENIDO.md.
 */
@Entity
@Table(name = "devlog_entry")
public class DevLogEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_code", nullable = false, unique = true, length = 10)
    private String sessionCode;

    @Column(name = "executed_on", nullable = false)
    private LocalDate executedOn;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 400)
    private String summary;

    @Column(name = "steps_md", columnDefinition = "text", nullable = false)
    private String stepsMd;

    /** Chips de metricas: solo lo medido (tests, commits, cobertura...). */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metrics = new LinkedHashMap<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DevLogStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected DevLogEntry() {
        // Requerido por JPA.
    }

    public DevLogEntry(String sessionCode, LocalDate executedOn, String title, String summary,
                       String stepsMd, Map<String, Object> metrics, Instant now) {
        this.sessionCode = sessionCode;
        this.executedOn = executedOn;
        this.title = title;
        this.summary = summary;
        this.stepsMd = stepsMd;
        this.metrics = metrics == null ? new LinkedHashMap<>() : new LinkedHashMap<>(metrics);
        this.status = DevLogStatus.BORRADOR;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void edit(String sessionCode, LocalDate executedOn, String title, String summary,
                     String stepsMd, Map<String, Object> metrics, Instant now) {
        this.sessionCode = sessionCode;
        this.executedOn = executedOn;
        this.title = title;
        this.summary = summary;
        this.stepsMd = stepsMd;
        this.metrics = metrics == null ? new LinkedHashMap<>() : new LinkedHashMap<>(metrics);
        this.updatedAt = now;
    }

    public void publish(Instant now) {
        this.status = DevLogStatus.PUBLICADO;
        this.updatedAt = now;
    }

    public Long getId() {
        return id;
    }

    public String getSessionCode() {
        return sessionCode;
    }

    public LocalDate getExecutedOn() {
        return executedOn;
    }

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    public String getStepsMd() {
        return stepsMd;
    }

    public Map<String, Object> getMetrics() {
        return metrics;
    }

    public DevLogStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
