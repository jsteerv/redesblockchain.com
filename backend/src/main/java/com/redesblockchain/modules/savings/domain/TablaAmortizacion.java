package com.redesblockchain.modules.savings.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabla de amortizacion francesa: cuota constante mientras el interes se calcula sobre
 * el saldo pendiente, de modo que cada cuota amortiza mas capital que la anterior.
 *
 * <p>La tabla se calcula a partir del capital, la tasa y el plazo, y no se guarda: es
 * determinista y el plan lleva la cuenta de las cuotas ya pagadas.
 */
public final class TablaAmortizacion {

    private static final int PLAZO_MAXIMO = 360;
    private static final MathContext PRECISION = MathContext.DECIMAL128;

    private TablaAmortizacion() {
    }

    public static List<Cuota> francesa(BigDecimal capital, Tasa tasa, int plazoMeses) {
        Importe.exigirPositivo(capital, "El capital");
        if (plazoMeses < 1 || plazoMeses > PLAZO_MAXIMO) {
            throw new IllegalArgumentException("El plazo tiene que estar entre 1 y " + PLAZO_MAXIMO + " meses");
        }
        BigDecimal tasaMensual = tasa.mensual();
        BigDecimal cuota = cuotaConstante(capital, tasaMensual, plazoMeses);
        List<Cuota> tabla = new ArrayList<>(plazoMeses);
        BigDecimal saldo = Importe.redondear(capital);
        for (int numero = 1; numero <= plazoMeses; numero++) {
            BigDecimal interes = Importe.redondear(saldo.multiply(tasaMensual));
            // La ultima cuota amortiza exactamente lo que queda, y asi el saldo acaba en cero
            // pese al redondeo de las anteriores.
            BigDecimal amortizacion = numero == plazoMeses ? saldo : cuota.subtract(interes);
            BigDecimal saldoRestante = Importe.redondear(saldo.subtract(amortizacion));
            tabla.add(new Cuota(numero, interes.add(amortizacion), interes, amortizacion, saldoRestante));
            saldo = saldoRestante;
        }
        return List.copyOf(tabla);
    }

    private static BigDecimal cuotaConstante(BigDecimal capital, BigDecimal tasaMensual, int plazoMeses) {
        if (tasaMensual.compareTo(BigDecimal.ZERO) == 0) {
            return Importe.redondear(capital.divide(BigDecimal.valueOf(plazoMeses), PRECISION));
        }
        BigDecimal factor = BigDecimal.ONE.add(tasaMensual).pow(plazoMeses, PRECISION);
        BigDecimal denominador = BigDecimal.ONE.subtract(BigDecimal.ONE.divide(factor, PRECISION));
        return capital.multiply(tasaMensual).divide(denominador, PRECISION).setScale(Importe.ESCALA, RoundingMode.HALF_UP);
    }
}
