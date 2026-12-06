package com.redesblockchain.modules.savings.application;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** Nuevo precio de mercado del colateral, en la moneda del prestamo. */
public record PrecioRequest(@NotNull @DecimalMin("0.01") BigDecimal precio) {
}
