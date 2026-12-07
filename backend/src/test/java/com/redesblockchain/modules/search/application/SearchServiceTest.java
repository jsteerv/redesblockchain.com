package com.redesblockchain.modules.search.application;

import com.redesblockchain.RelojMutable;
import com.redesblockchain.modules.search.infrastructure.ArticleSearchDao;
import com.redesblockchain.shared.application.Pagina;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    private static final String IP = "203.0.113.10";

    @Mock
    private ArticleSearchDao dao;

    private final RelojMutable reloj = new RelojMutable(Instant.parse("2026-12-07T10:00:00Z"));

    private SearchService servicio;

    @BeforeEach
    void setUp() {
        servicio = new SearchService(dao, reloj);
    }

    @Test
    void shouldDevolverUnaPaginaVaciaWhenLaConsultaEstaVacia() {
        Pagina<SearchResult> resultado = servicio.buscar("   ", 0, IP);

        assertThat(resultado.totalElementos()).isZero();
        assertThat(resultado.contenido()).isEmpty();
        verifyNoInteractions(dao);
    }

    @Test
    void shouldRecortarLaConsultaWhenEsDemasiadoLarga() {
        String larga = "a".repeat(250);
        when(dao.contar(anyString())).thenReturn(0L);
        when(dao.buscar(anyString(), anyInt(), anyInt())).thenReturn(List.of());

        servicio.buscar(larga, 0, IP);

        verify(dao).contar("a".repeat(200));
    }

    @Test
    void shouldCalcularElDesplazamientoWhenSePideUnaPaginaPosterior() {
        when(dao.contar("zafiro")).thenReturn(25L);
        when(dao.buscar("zafiro", 10, 20)).thenReturn(List.of());

        Pagina<SearchResult> resultado = servicio.buscar("zafiro", 2, IP);

        assertThat(resultado.totalPaginas()).isEqualTo(3);
        assertThat(resultado.tieneAnterior()).isTrue();
        assertThat(resultado.tieneSiguiente()).isFalse();
        verify(dao).buscar("zafiro", 10, 20);
    }

    @Test
    void shouldTratarLaPaginaNegativaComoLaPrimeraWhenSeBusca() {
        when(dao.contar("zafiro")).thenReturn(1L);
        when(dao.buscar("zafiro", 10, 0)).thenReturn(List.of());

        Pagina<SearchResult> resultado = servicio.buscar("zafiro", -3, IP);

        assertThat(resultado.numero()).isZero();
        verify(dao).buscar("zafiro", 10, 0);
    }

    @Test
    void shouldRechazarWhenLaIpSuperaElLimiteDeBusquedas() {
        when(dao.contar(anyString())).thenReturn(0L);
        when(dao.buscar(anyString(), anyInt(), anyInt())).thenReturn(List.of());
        for (int busqueda = 0; busqueda < SearchService.MAX_BUSQUEDAS_POR_IP; busqueda++) {
            servicio.buscar("zafiro", 0, IP);
        }

        assertThatThrownBy(() -> servicio.buscar("zafiro", 0, IP))
                .isInstanceOf(LimiteDeBusquedaExcedido.class)
                .hasMessageContaining("límite");
        verify(dao, times(SearchService.MAX_BUSQUEDAS_POR_IP)).contar("zafiro");
    }

    @Test
    void shouldVolverAPermitirWhenPasaLaVentana() {
        when(dao.contar(anyString())).thenReturn(0L);
        when(dao.buscar(anyString(), anyInt(), anyInt())).thenReturn(List.of());
        for (int busqueda = 0; busqueda < SearchService.MAX_BUSQUEDAS_POR_IP; busqueda++) {
            servicio.buscar("zafiro", 0, IP);
        }
        reloj.avanzar(SearchService.VENTANA_BUSQUEDA.plusSeconds(1));

        servicio.buscar("zafiro", 0, IP);

        verify(dao, times(SearchService.MAX_BUSQUEDAS_POR_IP + 1)).contar("zafiro");
    }

    @Test
    void shouldNoContarWhenLaConsultaEstaVacia() {
        for (int intento = 0; intento < SearchService.MAX_BUSQUEDAS_POR_IP + 5; intento++) {
            servicio.buscar("   ", 0, IP);
        }

        // Una consulta vacia no gasta el limite: la siguiente busqueda real pasa.
        servicio.buscar("zafiro", 0, IP);

        verify(dao).contar("zafiro");
    }

    @Test
    void shouldNoContarLasBusquedasDeOtraIp() {
        when(dao.contar(anyString())).thenReturn(0L);
        when(dao.buscar(anyString(), anyInt(), anyInt())).thenReturn(List.of());
        for (int busqueda = 0; busqueda < SearchService.MAX_BUSQUEDAS_POR_IP; busqueda++) {
            servicio.buscar("zafiro", 0, IP);
        }

        servicio.buscar("zafiro", 0, "198.51.100.7");

        verify(dao, times(SearchService.MAX_BUSQUEDAS_POR_IP + 1)).contar("zafiro");
    }
}
