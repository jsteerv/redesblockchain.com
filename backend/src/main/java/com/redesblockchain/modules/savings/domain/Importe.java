package com.redesblockchain.modules.savings.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Aritmetica de importes: dos decimales y redondeo al alza en el medio (0,005 → 0,01).
 * Todo importe del dominio pasa por aqui para que la escala sea siempre la misma.
 */
public final class Importe {

    public static final int ESCALA = 2;

    private static final BigDecimal CERO = BigDecimal.ZERO.setScale(ESCALA);

    private Importe() {
    }

    public static BigDecimal cero() {
        return CERO;
    }

    public static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(ESCALA, RoundingMode.HALF_UP);
    }

    public static boolean esPositivo(BigDecimal valor) {
        return valor != null && valor.compareTo(CERO) > 0;
    }

    public static void exigirPositivo(BigDecimal valor, String concepto) {
        if (!esPositivo(valor)) {
            throw new IllegalArgumentException(concepto + " tiene que ser mayor que cero");
        }
    }
}
