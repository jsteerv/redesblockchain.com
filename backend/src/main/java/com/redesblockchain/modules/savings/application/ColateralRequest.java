package com.redesblockchain.modules.savings.application;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Garantia de un prestamo: cantidad de un activo y su precio en la moneda del prestamo. */
public record ColateralRequest(
        @NotBlank @Size(max = 10, message = "{limite.caracteres}") String activo,
        @NotNull @DecimalMin("0.00000001") BigDecimal cantidad,
        @NotNull @DecimalMin("0.01") BigDecimal precio,
        @NotNull @DecimalMin("0.0001") @DecimalMax("1") BigDecimal umbralLiquidacion,
        @NotNull @DecimalMin("0") @DecimalMax("0.99") BigDecimal bonificacion) {
}
