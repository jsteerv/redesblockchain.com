package com.redesblockchain.modules.savings.domain;

import java.math.BigDecimal;
import java.math.MathContext;

/**
 * Tasa de interes anual en tanto por uno: 0.085 es un 8,5 %. Se guarda como fraccion
 * y no como porcentaje para no arrastrar la division entre cien en cada calculo.
 */
public record Tasa(BigDecimal anual) {

    private static final int DIAS_DEL_ANIO = 365;
    private static final MathContext PRECISION = MathContext.DECIMAL128;

    public Tasa {
        if (anual == null || anual.compareTo(BigDecimal.ZERO) < 0 || anual.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("La tasa anual tiene que estar entre 0 y 1 (0.085 es un 8,5 %)");
        }
        anual = anual.stripTrailingZeros();
    }

    /** Tasa equivalente de un mes, sin redondear: la usa la tabla de amortizacion. */
    public BigDecimal mensual() {
        return anual.divide(BigDecimal.valueOf(12), PRECISION);
    }

    /** Interes simple de un capital durante un numero de dias. */
    public BigDecimal interes(BigDecimal capital, long dias) {
        return Importe.redondear(capital.multiply(anual).multiply(BigDecimal.valueOf(dias))
                .divide(BigDecimal.valueOf(DIAS_DEL_ANIO), PRECISION));
    }
}
