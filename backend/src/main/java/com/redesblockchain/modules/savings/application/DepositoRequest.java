package com.redesblockchain.modules.savings.application;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Datos para abrir un deposito. La tasa va en tanto por uno: 0.085 es un 8,5 %. */
public record DepositoRequest(
        @NotBlank @Size(max = 160, message = "{limite.caracteres}") String nombre,
        @NotBlank @Pattern(regexp = "[A-Z]{2,10}", message = "{moneda.formato}") String moneda,
        @NotNull @DecimalMin("0") @DecimalMax("1") BigDecimal tasaAnual,
        @NotNull @DecimalMin("0.01") BigDecimal importeInicial) {
}
