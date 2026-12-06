package com.redesblockchain.modules.savings.domain;

import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Garantia de un prestamo: una cantidad de un activo distinto al prestado, valorada al
 * precio de mercado en la moneda del prestamo.
 *
 * <p>El factor de salud es el indicador del protocolo: cuanto colateral vale, aplicado el
 * umbral de liquidacion, frente a la deuda. Por debajo de 1, cualquiera puede liquidar.
 */
@Embeddable
public record Colateral(String activo, BigDecimal cantidad, BigDecimal precio,
                       BigDecimal umbralLiquidacion, BigDecimal bonificacion) {

    private static final int ESCALA_CANTIDAD = 8;
    private static final int ESCALA_FACTOR = 4;

    public Colateral {
        if (activo == null || activo.isBlank()) {
            throw new IllegalArgumentException("El colateral necesita un activo");
        }
        Importe.exigirPositivo(cantidad, "La cantidad de colateral");
        Importe.exigirPositivo(precio, "El precio del colateral");
        if (umbralLiquidacion == null || umbralLiquidacion.compareTo(BigDecimal.ZERO) <= 0
                || umbralLiquidacion.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("El umbral de liquidacion tiene que estar entre 0 y 1");
        }
        if (bonificacion == null || bonificacion.compareTo(BigDecimal.ZERO) < 0
                || bonificacion.compareTo(BigDecimal.ONE) >= 0) {
            throw new IllegalArgumentException("La bonificacion de liquidacion tiene que estar entre 0 y 1");
        }
        cantidad = cantidad.setScale(ESCALA_CANTIDAD, RoundingMode.HALF_UP);
        precio = Importe.redondear(precio);
    }

    /** Valor de mercado del colateral en la moneda del prestamo. */
    public BigDecimal valor() {
        return Importe.redondear(cantidad.multiply(precio));
    }

    public BigDecimal factorDeSalud(BigDecimal deuda) {
        return valor().multiply(umbralLiquidacion).divide(deuda, ESCALA_FACTOR, RoundingMode.HALF_UP);
    }

    public boolean esLiquidable(BigDecimal deuda) {
        return deuda.compareTo(Importe.cero()) > 0 && factorDeSalud(deuda).compareTo(BigDecimal.ONE) < 0;
    }

    /**
     * Cantidad de colateral que se lleva quien liquida: la deuda mas la bonificacion, sin
     * pasar nunca del colateral disponible.
     */
    public BigDecimal cantidadTomada(BigDecimal deuda) {
        BigDecimal conBonificacion = Importe.redondear(deuda.multiply(BigDecimal.ONE.add(bonificacion)));
        BigDecimal valorTomado = valor().min(conBonificacion);
        return valorTomado.divide(precio, ESCALA_CANTIDAD, RoundingMode.HALF_UP).min(cantidad);
    }

    public Colateral conPrecio(BigDecimal nuevoPrecio) {
        return new Colateral(activo, cantidad, nuevoPrecio, umbralLiquidacion, bonificacion);
    }

    public Colateral menos(BigDecimal cantidadTomada) {
        return new Colateral(activo, cantidad.subtract(cantidadTomada), precio, umbralLiquidacion, bonificacion);
    }
}
