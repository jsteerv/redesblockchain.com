package com.redesblockchain.modules.engagement.application;

import com.redesblockchain.RelojMutable;
import com.redesblockchain.modules.engagement.domain.PoliticaDeEnvio;
import com.redesblockchain.modules.engagement.infrastructure.SuscriptorDao;
import com.redesblockchain.modules.engagement.infrastructure.SuscriptorRepository;
import com.redesblockchain.shared.audit.AuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class NewsletterServiceTest {

    private static final String IP = "203.0.113.10";
    private static final Instant AHORA = Instant.parse("2026-12-07T10:00:00Z");
    private static final NewsletterRequest DATOS = new NewsletterRequest("Ana@Ejemplo.com", null);

    @Mock
    private SuscriptorRepository repository;

    @Mock
    private SuscriptorDao altas;

    @Mock
    private AuditService auditoria;

    private final RelojMutable reloj = new RelojMutable(AHORA);
    private NewsletterService servicio;

    @BeforeEach
    void setUp() {
        servicio = new NewsletterService(repository, altas, auditoria, reloj);
    }

    @Test
    void shouldDarDeAltaElCorreoNormalizadoWhenSeSuscribe() {
        assertThat(servicio.suscribir(DATOS, IP)).isTrue();

        verify(altas).insertarSiNoExiste("ana@ejemplo.com", AHORA);
        verifyNoInteractions(auditoria);
    }

    @Test
    void shouldDescartarElAltaWhenElCampoTrampaEstaRelleno() {
        assertThat(servicio.suscribir(new NewsletterRequest("ana@ejemplo.com", "http://spam"), IP)).isFalse();

        verifyNoInteractions(altas);
    }

    @Test
    void shouldRechazarWhenLaIpSuperaElLimiteDeAltas() {
        for (int alta = 0; alta < PoliticaDeEnvio.MAX_ALTAS_POR_IP; alta++) {
            servicio.suscribir(DATOS, IP);
        }

        assertThatThrownBy(() -> servicio.suscribir(DATOS, IP)).isInstanceOf(LimiteDeEnvioExcedido.class);
        verify(altas, times(PoliticaDeEnvio.MAX_ALTAS_POR_IP)).insertarSiNoExiste(
                anyString(), any());
    }

    @Test
    void shouldVolverAPermitirWhenPasaLaVentana() {
        for (int alta = 0; alta < PoliticaDeEnvio.MAX_ALTAS_POR_IP; alta++) {
            servicio.suscribir(DATOS, IP);
        }
        reloj.avanzar(PoliticaDeEnvio.VENTANA_FORMULARIOS.plusSeconds(1));

        assertThat(servicio.suscribir(DATOS, IP)).isTrue();
    }

    @Test
    void shouldNoDarDeAltaWhenElCorreoNoTieneFormato() {
        assertThatThrownBy(() -> servicio.suscribir(new NewsletterRequest("ana@", null), IP))
                .isInstanceOf(IllegalArgumentException.class);

        verify(altas, never()).insertarSiNoExiste(anyString(),
                any());
    }
}
