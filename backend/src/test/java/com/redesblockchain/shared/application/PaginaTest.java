package com.redesblockchain.shared.application;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PaginaTest {

    @Test
    void shouldMostrarUnaVentanaAlrededorDeLaActualWhenHayMuchasPaginas() {
        Pagina<String> pagina = new Pagina<>(List.of(), 5, 10, 100, 10);

        assertThat(pagina.numeros()).containsExactly(3, 4, 5, 6, 7);
        assertThat(pagina.tieneAnterior()).isTrue();
        assertThat(pagina.tieneSiguiente()).isTrue();
    }

    @Test
    void shouldNoMostrarNumerosWhenNoHayResultados() {
        Pagina<String> pagina = new Pagina<>(List.of(), 0, 10, 0, 0);

        assertThat(pagina.numeros()).isEmpty();
        assertThat(pagina.tieneAnterior()).isFalse();
        assertThat(pagina.tieneSiguiente()).isFalse();
    }

    @Test
    void shouldRecortarLaVentanaAlPrincipioWhenSeEstaEnLaPrimeraPagina() {
        Pagina<String> pagina = new Pagina<>(List.of(), 0, 10, 50, 5);

        assertThat(pagina.numeros()).containsExactly(0, 1, 2);
        assertThat(pagina.anterior()).isEqualTo(-1);
        assertThat(pagina.siguiente()).isEqualTo(1);
    }
}
