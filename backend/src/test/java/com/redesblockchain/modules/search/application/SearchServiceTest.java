package com.redesblockchain.modules.search.application;

import com.redesblockchain.modules.search.infrastructure.ArticleSearchDao;
import com.redesblockchain.shared.application.Pagina;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private ArticleSearchDao dao;

    private SearchService servicio;

    @BeforeEach
    void setUp() {
        servicio = new SearchService(dao);
    }

    @Test
    void shouldDevolverUnaPaginaVaciaWhenLaConsultaEstaVacia() {
        Pagina<SearchResult> resultado = servicio.buscar("   ", 0);

        assertThat(resultado.totalElementos()).isZero();
        assertThat(resultado.contenido()).isEmpty();
        verifyNoInteractions(dao);
    }

    @Test
    void shouldRecortarLaConsultaWhenEsDemasiadoLarga() {
        String larga = "a".repeat(250);
        when(dao.contar(anyString())).thenReturn(0L);
        when(dao.buscar(anyString(), anyInt(), anyInt())).thenReturn(List.of());

        servicio.buscar(larga, 0);

        verify(dao).contar("a".repeat(200));
    }

    @Test
    void shouldCalcularElDesplazamientoWhenSePideUnaPaginaPosterior() {
        when(dao.contar("zafiro")).thenReturn(25L);
        when(dao.buscar("zafiro", 10, 20)).thenReturn(List.of());

        Pagina<SearchResult> resultado = servicio.buscar("zafiro", 2);

        assertThat(resultado.totalPaginas()).isEqualTo(3);
        assertThat(resultado.tieneAnterior()).isTrue();
        assertThat(resultado.tieneSiguiente()).isFalse();
        verify(dao).buscar("zafiro", 10, 20);
    }

    @Test
    void shouldTratarLaPaginaNegativaComoLaPrimeraWhenSeBusca() {
        when(dao.contar("zafiro")).thenReturn(1L);
        when(dao.buscar("zafiro", 10, 0)).thenReturn(List.of());

        Pagina<SearchResult> resultado = servicio.buscar("zafiro", -3);

        assertThat(resultado.numero()).isZero();
        verify(dao).buscar("zafiro", 10, 0);
    }
}
