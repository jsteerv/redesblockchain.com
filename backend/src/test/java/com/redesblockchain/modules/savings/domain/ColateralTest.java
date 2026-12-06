package com.redesblockchain.modules.savings.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ColateralTest {

    /** 10 ETH a 2000 USDC, umbral de liquidacion del 80 % y bonificacion del 5 %. */
    private static Colateral colateral(String cantidad, String precio) {
        return new Colateral("ETH", new BigDecimal(cantidad), new BigDecimal(precio),
                new BigDecimal("0.8"), new BigDecimal("0.05"));
    }

    private static Colateral colateral() {
        return colateral("10", "2000");
    }

    @Test
    void shouldCalcularElValorDeMercadoWhenSePide() {
        assertThat(colateral().valor()).isEqualByComparingTo("20000.00");
    }

    @Test
    void shouldCalcularElFactorDeSaludWhenHayDeuda() {
        assertThat(colateral().factorDeSalud(new BigDecimal("10000"))).isEqualByComparingTo("1.6000");
    }

    @Test
    void shouldNoSerLiquidableWhenElFactorEsUnoOMayor() {
        assertThat(colateral().esLiquidable(new BigDecimal("16000"))).isFalse();
        assertThat(colateral().esLiquidable(new BigDecimal("15000"))).isFalse();
        assertThat(colateral().esLiquidable(BigDecimal.ZERO)).isFalse();
    }

    @Test
    void shouldSerLiquidableWhenElFactorEsMenorQueUno() {
        assertThat(colateral().esLiquidable(new BigDecimal("16001"))).isTrue();
    }

    @Test
    void shouldTomarLaDeudaMasLaBonificacionWhenSeLiquida() {
        // 10000 de deuda + 5 % = 10500 USDC, que a 2000 USDC/ETH son 5,25 ETH.
        assertThat(colateral().cantidadTomada(new BigDecimal("10000"))).isEqualByComparingTo("5.25");
    }

    @Test
    void shouldTomarTodoElColateralWhenNoAlcanzaParaLaDeuda() {
        assertThat(colateral().cantidadTomada(new BigDecimal("30000"))).isEqualByComparingTo("10");
    }

    @Test
    void shouldCambiarElPrecioWhenSeActualiza() {
        Colateral actualizado = colateral().conPrecio(new BigDecimal("1900"));

        assertThat(actualizado.precio()).isEqualByComparingTo("1900.00");
        assertThat(actualizado.cantidad()).isEqualByComparingTo("10");
        assertThat(actualizado.valor()).isEqualByComparingTo("19000.00");
    }

    @Test
    void shouldQuitarLaCantidadTomadaWhenSeLiquida() {
        assertThat(colateral().menos(new BigDecimal("5.25")).cantidad()).isEqualByComparingTo("4.75");
    }

    @Test
    void shouldLanzarIllegalArgumentWhenLaCantidadNoEsPositiva() {
        assertThatThrownBy(() -> colateral("0", "2000")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldLanzarIllegalArgumentWhenElPrecioNoEsPositivo() {
        assertThatThrownBy(() -> colateral("10", "0")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldLanzarIllegalArgumentWhenElUmbralNoEstaEntreCeroYUno() {
        assertThatThrownBy(() -> new Colateral("ETH", BigDecimal.ONE, BigDecimal.ONE,
                BigDecimal.ZERO, BigDecimal.ZERO)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Colateral("ETH", BigDecimal.ONE, BigDecimal.ONE,
                new BigDecimal("1.01"), BigDecimal.ZERO)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldLanzarIllegalArgumentWhenLaBonificacionNoEsValida() {
        assertThatThrownBy(() -> new Colateral("ETH", BigDecimal.ONE, BigDecimal.ONE,
                BigDecimal.ONE, new BigDecimal("1"))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Colateral("ETH", BigDecimal.ONE, BigDecimal.ONE,
                BigDecimal.ONE, new BigDecimal("-0.01"))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldLanzarIllegalArgumentWhenFaltaElActivo() {
        assertThatThrownBy(() -> new Colateral(" ", BigDecimal.ONE, BigDecimal.ONE,
                BigDecimal.ONE, BigDecimal.ZERO)).isInstanceOf(IllegalArgumentException.class);
    }
}
