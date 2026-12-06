package com.redesblockchain.modules.savings.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Anotacion del extracto de un plan. Solo se anade: el saldo del plan y el movimiento
 * se escriben en la misma transaccion, y {@code saldoResultante} deja el extracto
 * legible sin recalcular los movimientos anteriores.
 */
@Entity
@Table(name = "savings_movement")
public class MovimientoPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identificador del plan y no una relacion: el extracto no necesita navegar al plan. */
    @Column(name = "plan_id", nullable = false)
    private Long planId;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false, length = 20)
    private TipoMovimiento tipo;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal importe;

    @Column(name = "balance_after", nullable = false, precision = 18, scale = 2)
    private BigDecimal saldoResultante;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected MovimientoPlan() {
        // Requerido por JPA.
    }

    public MovimientoPlan(Long planId, TipoMovimiento tipo, BigDecimal importe, BigDecimal saldoResultante,
                          Instant createdAt) {
        this.planId = planId;
        this.tipo = tipo;
        this.importe = Importe.redondear(importe);
        this.saldoResultante = Importe.redondear(saldoResultante);
        this.createdAt = createdAt;
    }

    /** Primer movimiento del plan: el deposito inicial o la entrega del capital prestado. */
    public static MovimientoPlan apertura(PlanAhorro plan, Instant now) {
        TipoMovimiento tipo = plan.getTipo() == TipoPlan.DEPOSITO ? TipoMovimiento.DEPOSITO : TipoMovimiento.DESEMBOLSO;
        return new MovimientoPlan(plan.getId(), tipo, plan.getCapital(), plan.getSaldo(), now);
    }

    public Long getId() {
        return id;
    }

    public Long getPlanId() {
        return planId;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public BigDecimal getSaldoResultante() {
        return saldoResultante;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
