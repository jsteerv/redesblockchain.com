package com.redesblockchain.modules.savings.domain;

import java.math.BigDecimal;

/**
 * Una cuota de la tabla de amortizacion: lo que se paga (interes y capital) y el saldo
 * que queda despues. {@code numero} empieza en 1.
 */
public record Cuota(int numero, BigDecimal cuota, BigDecimal interes, BigDecimal amortizacion, BigDecimal saldo) {
}
