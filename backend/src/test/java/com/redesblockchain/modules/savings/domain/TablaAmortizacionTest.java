package com.redesblockchain.modules.savings.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TablaAmortizacionTest {

    private static final BigDecimal CAPITAL = new BigDecimal("10000");
    private static final Tasa TASA = new Tasa(new BigDecimal("0.12"));

    private static List<Cuota> tabla(BigDecimal capital, String tasa, int plazo) {
        return TablaAmortizacion.francesa(capital, new Tasa(new BigDecimal(tasa)), plazo);
    }

    @Test
    void shouldCalcularLaPrimeraCuotaWhenElInteresEsMensual() {
        Cuota primera = tabla(CAPITAL, "0.12", 12).get(0);

        assertThat(primera.numero()).isEqualTo(1);
        assertThat(primera.cuota()).isEqualByComparingTo("888.49");
        assertThat(primera.interes()).isEqualByComparingTo("100.00");
        assertThat(primera.amortizacion()).isEqualByComparingTo("788.49");
        assertThat(primera.saldo()).isEqualByComparingTo("9211.51");
    }

    @Test
    void shouldMantenerLaCuotaConstanteWhenAvanzaLaTabla() {
        List<Cuota> tabla = tabla(CAPITAL, "0.12", 12);

        assertThat(tabla).hasSize(12);
        assertThat(tabla.subList(0, 11)).allSatisfy(cuota ->
                assertThat(cuota.cuota()).isEqualByComparingTo("888.49"));
        // Cada cuota amortiza mas capital que la anterior, porque el interes baja.
        assertThat(tabla.get(1).amortizacion()).isGreaterThan(tabla.get(0).amortizacion());
        assertThat(tabla.get(1).interes()).isLessThan(tabla.get(0).interes());
    }

    @Test
    void shouldAmortizarTodoElCapitalWhenTerminaLaTabla() {
        List<Cuota> tabla = tabla(CAPITAL, "0.12", 12);

        BigDecimal amortizado = tabla.stream().map(Cuota::amortizacion)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(amortizado).isEqualByComparingTo("10000.00");

        Cuota ultima = tabla.get(11);
        assertThat(ultima.numero()).isEqualTo(12);
        // La ultima cuota ajusta el redondeo de las anteriores para dejar el saldo a cero.
        assertThat(ultima.cuota()).isEqualByComparingTo("888.47");
        assertThat(ultima.saldo()).isEqualByComparingTo("0.00");
    }

    @Test
    void shouldRepartirElCapitalEnPartesIgualesWhenLaTasaEsCero() {
        List<Cuota> tabla = tabla(new BigDecimal("1200"), "0", 12);

        assertThat(tabla).hasSize(12);
        assertThat(tabla).allSatisfy(cuota -> {
            assertThat(cuota.cuota()).isEqualByComparingTo("100.00");
            assertThat(cuota.interes()).isEqualByComparingTo("0.00");
        });
        assertThat(tabla.get(11).saldo()).isEqualByComparingTo("0.00");
    }

    @Test
    void shouldAmortizarTodoEnUnaCuotaWhenElPlazoEsDeUnMes() {
        List<Cuota> tabla = tabla(new BigDecimal("1000"), "0.12", 1);

        assertThat(tabla).singleElement().satisfies(cuota -> {
            assertThat(cuota.interes()).isEqualByComparingTo("10.00");
            assertThat(cuota.amortizacion()).isEqualByComparingTo("1000.00");
            assertThat(cuota.saldo()).isEqualByComparingTo("0.00");
        });
    }

    @Test
    void shouldLanzarIllegalArgumentWhenElPlazoNoEsValido() {
        assertThatThrownBy(() -> TablaAmortizacion.francesa(CAPITAL, TASA, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> TablaAmortizacion.francesa(CAPITAL, TASA, 361))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldLanzarIllegalArgumentWhenElCapitalNoEsPositivo() {
        assertThatThrownBy(() -> TablaAmortizacion.francesa(BigDecimal.ZERO, TASA, 12))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
