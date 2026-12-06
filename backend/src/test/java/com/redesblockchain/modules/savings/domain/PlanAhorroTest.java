package com.redesblockchain.modules.savings.domain;

import com.redesblockchain.shared.domain.Conflicto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlanAhorroTest {

    private static final Instant AHORA = Instant.parse("2026-12-06T10:00:00Z");
    private static final Tasa TASA_DEPOSITO = new Tasa(new BigDecimal("0.085"));
    private static final Tasa TASA_PRESTAMO = new Tasa(new BigDecimal("0.12"));

    private static PlanAhorro deposito() {
        return PlanAhorro.deposito("Ahorro", "USDC", TASA_DEPOSITO, new BigDecimal("1000"), AHORA);
    }

    /** 10 000 USDC a 12 % anual a 12 meses, con 10 ETH a 2000 USDC de colateral. */
    private static PlanAhorro prestamo() {
        return prestamo(new Colateral("ETH", new BigDecimal("10"), new BigDecimal("2000"),
                new BigDecimal("0.8"), new BigDecimal("0.05")));
    }

    private static PlanAhorro prestamo(Colateral colateral) {
        return PlanAhorro.prestamo("Prestamo", "USDC", TASA_PRESTAMO, new BigDecimal("10000"), 12, colateral, AHORA);
    }

    private static BigDecimal importe(MovimientoPlan movimiento) {
        return movimiento.getImporte();
    }

    // ---------- Deposito ----------

    @Test
    void shouldNacerActivoConElSaldoInicialWhenSeAbreUnDeposito() {
        PlanAhorro plan = deposito();

        assertThat(plan.getTipo()).isEqualTo(TipoPlan.DEPOSITO);
        assertThat(plan.getEstado()).isEqualTo(EstadoPlan.ACTIVO);
        assertThat(plan.getSaldo()).isEqualByComparingTo("1000.00");
        assertThat(plan.getUltimoDevengo()).isEqualTo(AHORA);
        assertThat(plan.factorDeSalud()).isNull();
        assertThat(plan.esLiquidable()).isFalse();
    }

    @Test
    void shouldAnotarElDepositoInicialWhenSeAbreUnDeposito() {
        MovimientoPlan apertura = MovimientoPlan.apertura(deposito(), AHORA);

        assertThat(apertura.getTipo()).isEqualTo(TipoMovimiento.DEPOSITO);
        assertThat(importe(apertura)).isEqualByComparingTo("1000.00");
        assertThat(apertura.getSaldoResultante()).isEqualByComparingTo("1000.00");
    }

    @Test
    void shouldSumarAlSaldoWhenSeDeposita() {
        PlanAhorro plan = deposito();

        MovimientoPlan movimiento = plan.depositar(new BigDecimal("500"), AHORA.plusSeconds(60));

        assertThat(plan.getSaldo()).isEqualByComparingTo("1500.00");
        assertThat(movimiento.getTipo()).isEqualTo(TipoMovimiento.DEPOSITO);
        assertThat(importe(movimiento)).isEqualByComparingTo("500.00");
        assertThat(movimiento.getSaldoResultante()).isEqualByComparingTo("1500.00");
    }

    @Test
    void shouldRestarDelSaldoWhenSeRetira() {
        PlanAhorro plan = deposito();

        MovimientoPlan movimiento = plan.retirar(new BigDecimal("400"), AHORA.plusSeconds(60));

        assertThat(plan.getSaldo()).isEqualByComparingTo("600.00");
        assertThat(plan.getEstado()).isEqualTo(EstadoPlan.ACTIVO);
        assertThat(movimiento.getTipo()).isEqualTo(TipoMovimiento.RETIRO);
        assertThat(importe(movimiento)).isEqualByComparingTo("400.00");
    }

    @Test
    void shouldCerrarElPlanWhenSeRetiraTodo() {
        PlanAhorro plan = deposito();

        plan.retirar(new BigDecimal("1000"), AHORA.plusSeconds(60));

        assertThat(plan.getSaldo()).isEqualByComparingTo("0.00");
        assertThat(plan.getEstado()).isEqualTo(EstadoPlan.CERRADO);
    }

    @Test
    void shouldLanzarConflictoWhenSeRetiraMasDelSaldo() {
        PlanAhorro plan = deposito();

        assertThatThrownBy(() -> plan.retirar(new BigDecimal("1000.01"), AHORA))
                .isInstanceOf(Conflicto.class)
                .hasMessageContaining("1000.00 USDC");
        assertThat(plan.getSaldo()).isEqualByComparingTo("1000.00");
    }

    @Test
    void shouldLanzarIllegalArgumentWhenElImporteNoEsPositivo() {
        PlanAhorro plan = deposito();

        assertThatThrownBy(() -> plan.depositar(BigDecimal.ZERO, AHORA))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> plan.retirar(new BigDecimal("-1"), AHORA))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldDevengarInteresWhenPasanTreintaDias() {
        PlanAhorro plan = deposito();

        Optional<MovimientoPlan> movimiento = plan.devengarInteres(AHORA.plus(Duration.ofDays(30)));

        assertThat(plan.getSaldo()).isEqualByComparingTo("1006.99");
        assertThat(movimiento).get().satisfies(interes -> {
            assertThat(interes.getTipo()).isEqualTo(TipoMovimiento.INTERES);
            assertThat(importe(interes)).isEqualByComparingTo("6.99");
        });
    }

    @Test
    void shouldNoDevengarWhenNoHaPasadoNiUnDia() {
        PlanAhorro plan = deposito();

        assertThat(plan.devengarInteres(AHORA.plus(Duration.ofHours(23)))).isEmpty();
        assertThat(plan.devengarInteres(AHORA)).isEmpty();
        assertThat(plan.getSaldo()).isEqualByComparingTo("1000.00");
    }

    @Test
    void shouldNoDevengarWhenElInteresRedondeaACero() {
        PlanAhorro plan = PlanAhorro.deposito("Ahorro", "USDC", TASA_DEPOSITO, new BigDecimal("0.01"), AHORA);

        assertThat(plan.devengarInteres(AHORA.plus(Duration.ofDays(1)))).isEmpty();
        assertThat(plan.getSaldo()).isEqualByComparingTo("0.01");
        // El devengo queda anotado: no se acumulan dias que no devengaron nada.
        assertThat(plan.getUltimoDevengo()).isEqualTo(AHORA.plus(Duration.ofDays(1)));
    }

    @Test
    void shouldLanzarConflictoWhenSeOperaUnPlanCerrado() {
        PlanAhorro plan = deposito();
        plan.retirar(new BigDecimal("1000"), AHORA);

        assertThatThrownBy(() -> plan.depositar(new BigDecimal("100"), AHORA))
                .isInstanceOf(Conflicto.class)
                .hasMessageContaining("CERRADO");
    }

    // ---------- Prestamo ----------

    @Test
    void shouldNacerConLaDeudaYElColateralWhenSePideUnPrestamo() {
        PlanAhorro plan = prestamo();

        assertThat(plan.getTipo()).isEqualTo(TipoPlan.PRESTAMO);
        assertThat(plan.getEstado()).isEqualTo(EstadoPlan.ACTIVO);
        assertThat(plan.getSaldo()).isEqualByComparingTo("10000.00");
        assertThat(plan.factorDeSalud()).isEqualByComparingTo("1.6000");
        assertThat(plan.esLiquidable()).isFalse();
        assertThat(plan.tablaAmortizacion()).hasSize(12);
    }

    @Test
    void shouldAnotarLaEntregaDelCapitalWhenSePideUnPrestamo() {
        MovimientoPlan apertura = MovimientoPlan.apertura(prestamo(), AHORA);

        assertThat(apertura.getTipo()).isEqualTo(TipoMovimiento.DESEMBOLSO);
        assertThat(importe(apertura)).isEqualByComparingTo("10000.00");
    }

    @Test
    void shouldLanzarIllegalArgumentWhenElColateralNoCubreElPrestamo() {
        Colateral insuficiente = new Colateral("ETH", BigDecimal.ONE, new BigDecimal("2000"),
                new BigDecimal("0.8"), new BigDecimal("0.05"));

        assertThatThrownBy(() -> prestamo(insuficiente))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("factor de salud");
    }

    @Test
    void shouldLanzarIllegalArgumentWhenElPrestamoNoTieneColateral() {
        assertThatThrownBy(() -> PlanAhorro.prestamo("Prestamo", "USDC", TASA_PRESTAMO, new BigDecimal("10000"), 12,
                null, AHORA)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldReducirLaDeudaWhenSePagaUnaCuota() {
        PlanAhorro plan = prestamo();

        List<MovimientoPlan> movimientos = plan.pagarCuota(AHORA.plus(Duration.ofDays(30)));

        assertThat(plan.getSaldo()).isEqualByComparingTo("9211.51");
        assertThat(plan.getCuotasPagadas()).isEqualTo(1);
        assertThat(movimientos).extracting(MovimientoPlan::getTipo)
                .containsExactly(TipoMovimiento.INTERES, TipoMovimiento.AMORTIZACION);
        assertThat(importe(movimientos.get(0))).isEqualByComparingTo("100.00");
        assertThat(importe(movimientos.get(1))).isEqualByComparingTo("788.49");
        assertThat(movimientos.get(1).getSaldoResultante()).isEqualByComparingTo("9211.51");
    }

    @Test
    void shouldCerrarElPrestamoWhenSePaganTodasLasCuotas() {
        PlanAhorro plan = prestamo();

        for (int cuota = 1; cuota <= 12; cuota++) {
            plan.pagarCuota(AHORA.plus(Duration.ofDays(30L * cuota)));
        }

        assertThat(plan.getSaldo()).isEqualByComparingTo("0.00");
        assertThat(plan.getEstado()).isEqualTo(EstadoPlan.CERRADO);
        assertThat(plan.getCuotasPagadas()).isEqualTo(12);
        assertThatThrownBy(() -> plan.pagarCuota(AHORA.plus(Duration.ofDays(400))))
                .isInstanceOf(Conflicto.class)
                .hasMessageContaining("CERRADO");
    }

    @Test
    void shouldVolverseLiquidableWhenCaeElPrecioDelColateral() {
        PlanAhorro plan = prestamo();
        plan.pagarCuota(AHORA.plus(Duration.ofDays(30)));

        plan.actualizarPrecioColateral(new BigDecimal("1100"), AHORA.plus(Duration.ofDays(31)));

        assertThat(plan.factorDeSalud()).isEqualByComparingTo("0.9553");
        assertThat(plan.esLiquidable()).isTrue();
    }

    @Test
    void shouldSaldarLaDeudaYDevolverElSobranteWhenSeLiquida() {
        PlanAhorro plan = prestamo();
        plan.pagarCuota(AHORA.plus(Duration.ofDays(30)));
        plan.actualizarPrecioColateral(new BigDecimal("1100"), AHORA.plus(Duration.ofDays(31)));

        Liquidacion liquidacion = plan.liquidar(AHORA.plus(Duration.ofDays(32)));

        assertThat(plan.getSaldo()).isEqualByComparingTo("0.00");
        assertThat(plan.getEstado()).isEqualTo(EstadoPlan.LIQUIDADO);
        assertThat(liquidacion.deudaSaldada()).isEqualByComparingTo("9211.51");
        // 9211,51 + 5 % = 9672,09 USDC, que a 1100 USDC/ETH son 8,79280909 ETH.
        assertThat(liquidacion.colateralTomado()).isEqualByComparingTo("8.79280909");
        assertThat(liquidacion.colateralRestante()).isEqualByComparingTo("1.20719091");
        assertThat(liquidacion.movimiento().getTipo()).isEqualTo(TipoMovimiento.LIQUIDACION);
        assertThat(importe(liquidacion.movimiento())).isEqualByComparingTo("9211.51");
        assertThat(plan.esLiquidable()).isFalse();
    }

    @Test
    void shouldLanzarConflictoWhenSeLiquidaUnPrestamoSano() {
        PlanAhorro plan = prestamo();

        assertThatThrownBy(() -> plan.liquidar(AHORA))
                .isInstanceOf(Conflicto.class)
                .hasMessageContaining("factor de salud");
    }

    @Test
    void shouldNoAdmitirOperacionesDePrestamoWhenElPlanEsUnDeposito() {
        PlanAhorro plan = deposito();

        assertThatThrownBy(() -> plan.pagarCuota(AHORA)).isInstanceOf(Conflicto.class);
        assertThatThrownBy(() -> plan.liquidar(AHORA)).isInstanceOf(Conflicto.class);
        assertThatThrownBy(() -> plan.actualizarPrecioColateral(BigDecimal.ONE, AHORA))
                .isInstanceOf(Conflicto.class);
        assertThatThrownBy(plan::tablaAmortizacion).isInstanceOf(Conflicto.class);
    }

    @Test
    void shouldNoAdmitirOperacionesDeDepositoWhenElPlanEsUnPrestamo() {
        PlanAhorro plan = prestamo();

        assertThatThrownBy(() -> plan.depositar(BigDecimal.ONE, AHORA)).isInstanceOf(Conflicto.class);
        assertThatThrownBy(() -> plan.retirar(BigDecimal.ONE, AHORA)).isInstanceOf(Conflicto.class);
        assertThatThrownBy(() -> plan.devengarInteres(AHORA)).isInstanceOf(Conflicto.class);
    }
}
