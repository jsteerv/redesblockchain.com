package com.redesblockchain.modules.engagement.application;

import com.redesblockchain.RelojMutable;
import com.redesblockchain.modules.engagement.domain.MensajeContacto;
import com.redesblockchain.modules.engagement.domain.PoliticaDeEnvio;
import com.redesblockchain.modules.engagement.infrastructure.MensajeContactoRepository;
import com.redesblockchain.shared.audit.AuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
class ContactoServiceTest {

    private static final String IP = "203.0.113.10";
    private static final Instant AHORA = Instant.parse("2026-12-07T10:00:00Z");
    private static final ContactoRequest DATOS =
            new ContactoRequest("Ana", "Ana@Ejemplo.com", "Hola", "Quiero escribirte.", null);

    @Mock
    private MensajeContactoRepository repository;

    @Mock
    private AuditService auditoria;

    private final RelojMutable reloj = new RelojMutable(AHORA);
    private ContactoService servicio;

    @BeforeEach
    void setUp() {
        servicio = new ContactoService(repository, auditoria, reloj);
    }

    @Test
    void shouldGuardarElMensajeNormalizadoWhenSeEnvia() {
        assertThat(servicio.enviar(DATOS, IP)).isTrue();

        ArgumentCaptor<MensajeContacto> guardado = ArgumentCaptor.forClass(MensajeContacto.class);
        verify(repository).save(guardado.capture());
        assertThat(guardado.getValue().getNombre()).isEqualTo("Ana");
        assertThat(guardado.getValue().getCorreo()).isEqualTo("ana@ejemplo.com");
        assertThat(guardado.getValue().getCreatedAt()).isEqualTo(AHORA);
        // Lo que escribe un visitante no se audita: no hay actor y son datos personales.
        verifyNoInteractions(auditoria);
    }

    @Test
    void shouldDescartarElEnvioWhenElCampoTrampaEstaRelleno() {
        ContactoRequest robot = new ContactoRequest("Ana", "ana@ejemplo.com", null, "Quiero escribirte.", "http://spam");

        assertThat(servicio.enviar(robot, IP)).isFalse();

        verify(repository, never()).save(any());
    }

    @Test
    void shouldRechazarWhenLaIpSuperaElLimiteDeEnvios() {
        for (int envio = 0; envio < PoliticaDeEnvio.MAX_MENSAJES_POR_IP; envio++) {
            servicio.enviar(DATOS, IP);
        }

        assertThatThrownBy(() -> servicio.enviar(DATOS, IP))
                .isInstanceOf(LimiteDeEnvioExcedido.class)
                .hasMessageContaining("límite");
        verify(repository, times(PoliticaDeEnvio.MAX_MENSAJES_POR_IP)).save(
                any());
    }

    @Test
    void shouldVolverAPermitirWhenPasaLaVentana() {
        for (int envio = 0; envio < PoliticaDeEnvio.MAX_MENSAJES_POR_IP; envio++) {
            servicio.enviar(DATOS, IP);
        }
        reloj.avanzar(PoliticaDeEnvio.VENTANA_FORMULARIOS.plusSeconds(1));

        assertThat(servicio.enviar(DATOS, IP)).isTrue();
    }

    @Test
    void shouldNoContarLosEnviosDeOtraIp() {
        for (int envio = 0; envio < PoliticaDeEnvio.MAX_MENSAJES_POR_IP; envio++) {
            servicio.enviar(DATOS, IP);
        }

        assertThat(servicio.enviar(DATOS, "198.51.100.7")).isTrue();
    }
}
