package com.redesblockchain.modules.savings.domain;

import java.math.BigDecimal;

/**
 * Resultado de liquidar un prestamo: la deuda que queda saldada, el colateral que se
 * lleva quien liquida y el que recupera el prestatario.
 */
public record Liquidacion(BigDecimal deudaSaldada, BigDecimal colateralTomado, BigDecimal colateralRestante,
                          MovimientoPlan movimiento) {
}
