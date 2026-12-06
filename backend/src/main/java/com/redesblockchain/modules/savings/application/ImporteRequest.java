package com.redesblockchain.modules.savings.application;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** Importe de un deposito o de un retiro. */
public record ImporteRequest(@NotNull @DecimalMin("0.01") BigDecimal importe) {
}
