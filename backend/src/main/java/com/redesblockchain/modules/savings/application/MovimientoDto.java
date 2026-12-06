package com.redesblockchain.modules.savings.application;

import com.redesblockchain.modules.savings.domain.MovimientoPlan;

import java.math.BigDecimal;
import java.time.Instant;

/** Anotacion del extracto de un plan tal como la devuelve la API. */
public record MovimientoDto(Long id, Long planId, String tipo, BigDecimal importe, BigDecimal saldoResultante,
                            Instant createdAt) {

    public static MovimientoDto de(MovimientoPlan movimiento) {
        return new MovimientoDto(movimiento.getId(), movimiento.getPlanId(), movimiento.getTipo().name(),
                movimiento.getImporte(), movimiento.getSaldoResultante(), movimiento.getCreatedAt());
    }
}
