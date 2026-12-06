package com.redesblockchain.modules.savings.application;

import java.math.BigDecimal;

/** Colateral de un prestamo tal como lo devuelve la API, con su valor de mercado. */
public record ColateralDto(String activo, BigDecimal cantidad, BigDecimal precio, BigDecimal valor,
                           BigDecimal umbralLiquidacion, BigDecimal bonificacion) {
}
