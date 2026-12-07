package com.redesblockchain.modules.engagement.application;

import com.redesblockchain.RelojMutable;
import com.redesblockchain.modules.engagement.domain.PoliticaDeEnvio;
import com.redesblockchain.modules.engagement.infrastructure.PageViewDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.doThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class VisitasServiceTest {

    private static final Long ARTICULO = 7L;
    private static final String IP = "203.0.113.10";
    private static final String NAVEGADOR = "Mozilla/5.0 (X11; Linux x86_64) Chrome/131.0 Safari/537.36";
    private static final Instant AHORA = Instant.parse("2026-12-07T23:30:00Z");
    private static final LocalDate HOY = LocalDate.of(2026, 12, 7);
    private static final int ARTICULOS_MAS_LEIDOS = 10;

    @Mock
    private PageViewDao dao;

    private final RelojMutable reloj = new RelojMutable(AHORA);
    private VisitasService servicio;

    @BeforeEach
    void setUp() {
        servicio = new VisitasService(dao, reloj);
    }

    @Test
    void shouldSumarLaVisitaDelDiaWhenEsUnVisitante() {
        servicio.registrar(ARTICULO, IP, NAVEGADOR, false);

        verify(dao).registrar(ARTICULO, HOY);
    }

    @Test
    void shouldNoContarWhenTieneSesionAbiertaEnElPanel() {
        servicio.registrar(ARTICULO, IP, NAVEGADOR, true);

        verifyNoInteractions(dao);
    }

    @Test
    void shouldNoContarWhenElAgenteEsDeUnRastreador() {
        servicio.registrar(ARTICULO, IP, "Googlebot/2.1", false);

        verifyNoInteractions(dao);
    }

    @Test
    void shouldNoContarWhenLaIpSuperaElLimiteDelArticulo() {
        for (int visita = 0; visita < PoliticaDeEnvio.MAX_VISITAS_POR_ARTICULO; visita++) {
            servicio.registrar(ARTICULO, IP, NAVEGADOR, false);
        }
        servicio.registrar(ARTICULO, IP, NAVEGADOR, false);

        verify(dao, times(PoliticaDeEnvio.MAX_VISITAS_POR_ARTICULO)).registrar(ARTICULO, HOY);
    }

    @Test
    void shouldContarCadaArticuloPorSeparadoWhenLaIpEsLaMisma() {
        for (int visita = 0; visita < PoliticaDeEnvio.MAX_VISITAS_POR_ARTICULO; visita++) {
            servicio.registrar(ARTICULO, IP, NAVEGADOR, false);
        }
        servicio.registrar(ARTICULO + 1, IP, NAVEGADOR, false);

        verify(dao).registrar(ARTICULO + 1, HOY);
    }

    @Test
    void shouldVolverAContarWhenPasaLaVentana() {
        for (int visita = 0; visita < PoliticaDeEnvio.MAX_VISITAS_POR_ARTICULO; visita++) {
            servicio.registrar(ARTICULO, IP, NAVEGADOR, false);
        }
        reloj.avanzar(PoliticaDeEnvio.VENTANA_VISITAS.plusSeconds(1));

        servicio.registrar(ARTICULO, IP, NAVEGADOR, false);

        verify(dao, times(PoliticaDeEnvio.MAX_VISITAS_POR_ARTICULO + 1)).registrar(ARTICULO, HOY);
    }

    @Test
    void shouldPerderLaVisitaSinFallarWhenLaBaseDeDatosNoResponde() {
        doThrow(new DataAccessResourceFailureException("sin conexion")).when(dao).registrar(ARTICULO, HOY);

        assertThatCode(() -> servicio.registrar(ARTICULO, IP, NAVEGADOR, false)).doesNotThrowAnyException();
    }

    @Test
    void shouldAcotarElPeriodoWhenSePideUnResumen() {
        servicio.resumen(0);

        // Un dia como minimo, hoy incluido: la fecha sale del reloj inyectado, no del sistema.
        verify(dao).totalDesde(HOY);
        verify(dao).porDiaDesde(HOY);
        verify(dao).porArticuloDesde(HOY, ARTICULOS_MAS_LEIDOS);
    }

    @Test
    void shouldDevolverElPeriodoAcotadoWhenSePideMasDeUnAno() {
        assertThat(servicio.resumen(VisitasService.DIAS_MAXIMOS + 100).dias()).isEqualTo(VisitasService.DIAS_MAXIMOS);
    }
}
