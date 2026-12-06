package com.redesblockchain.modules.savings.application;

import com.redesblockchain.modules.savings.domain.Colateral;
import com.redesblockchain.modules.savings.domain.PlanAhorro;

import java.math.BigDecimal;
import java.time.Instant;

/** Plan de ahorro o prestamo tal como lo devuelve la API. */
public record PlanDto(Long id, String nombre, String tipo, String moneda, BigDecimal tasaAnual,
                      BigDecimal capital, Integer plazoMeses, String estado, BigDecimal saldo,
                      ColateralDto colateral, int cuotasPagadas, BigDecimal factorDeSalud, boolean liquidable,
                      Instant createdAt, Instant updatedAt) {

    public static PlanDto de(PlanAhorro plan) {
        Colateral colateral = plan.getColateral();
        return new PlanDto(plan.getId(), plan.getNombre(), plan.getTipo().name(), plan.getMoneda(),
                plan.getTasa().anual(), plan.getCapital(), plan.getPlazoMeses(), plan.getEstado().name(),
                plan.getSaldo(), colateral == null ? null : new ColateralDto(colateral.activo(), colateral.cantidad(),
                colateral.precio(), colateral.valor(), colateral.umbralLiquidacion(), colateral.bonificacion()),
                plan.getCuotasPagadas(), plan.factorDeSalud(), plan.esLiquidable(), plan.getCreatedAt(),
                plan.getUpdatedAt());
    }
}
