package com.redesblockchain.modules.savings.application;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Datos para pedir un prestamo: capital, tasa, plazo en meses y colateral. */
public record PrestamoRequest(
        @NotBlank @Size(max = 160, message = "{limite.caracteres}") String nombre,
        @NotBlank @Pattern(regexp = "[A-Z]{2,10}", message = "{moneda.formato}") String moneda,
        @NotNull @DecimalMin("0") @DecimalMax("1") BigDecimal tasaAnual,
        @NotNull @DecimalMin("0.01") BigDecimal capital,
        @Min(1) @Max(360) int plazoMeses,
        @NotNull @Valid ColateralRequest colateral) {
}
