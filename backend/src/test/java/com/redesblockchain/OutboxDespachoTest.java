package com.redesblockchain;

import com.redesblockchain.modules.outbox.application.ManejadorEvento;
import com.redesblockchain.modules.outbox.application.OutboxDispatcher;
import com.redesblockchain.modules.outbox.application.OutboxService;
import com.redesblockchain.modules.outbox.domain.EventoDominio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Entrega real de eventos contra la base de datos. No es transaccional a proposito: el
 * dispatcher usa transacciones propias y no puede ver lo que un test no ha confirmado.
 */
class OutboxDespachoTest extends IntegrationTest {

    private static final String TIPO_QUE_FALLA = "prueba.fallar";

    @TestConfiguration
    static class ManejadorQueFalla {

        @Bean
        ManejadorEvento fallaEnPruebas() {
            return new ManejadorEvento() {
                @Override
                public boolean admite(String tipo) {
                    return TIPO_QUE_FALLA.equals(tipo);
                }

                @Override
                public void manejar(EventoDominio evento) {
                    throw new IllegalStateException("fallo de prueba");
                }
            };
        }
    }

    @Autowired
    private OutboxDispatcher dispatcher;

    @Autowired
    private OutboxService outbox;

    @Autowired
    private TransactionTemplate transacciones;

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void limpiar() {
        transacciones.executeWithoutResult(estado ->
                jdbc.update("DELETE FROM outbox_event WHERE aggregate_type = 'prueba'"));
    }

    @Test
    void shouldMarcarComoPublicadoWhenElDespachadorEntrega() {
        Long id = registrar("prueba.entregar");

        assertThat(dispatcher.despachar()).isEqualTo(1);

        Map<String, Object> evento = estadoDe(id);
        assertThat(evento.get("status")).isEqualTo("PUBLICADO");
        assertThat(evento.get("attempts")).isEqualTo(0);
        assertThat(evento.get("published_at")).isNotNull();
        assertThat(evento.get("last_error")).isNull();

        // Ya no queda nada pendiente: una segunda pasada no lo vuelve a entregar.
        assertThat(dispatcher.despachar()).isZero();
    }

    @Test
    void shouldDescartarElEventoWhenLaEntregaFallaTresVeces() {
        Long id = registrar(TIPO_QUE_FALLA);

        dispatcher.despachar();
        dispatcher.despachar();
        dispatcher.despachar();

        Map<String, Object> evento = estadoDe(id);
        assertThat(evento.get("status")).isEqualTo("FALLIDO");
        assertThat(evento.get("attempts")).isEqualTo(3);
        assertThat((String) evento.get("last_error")).contains("fallo de prueba");
        assertThat(evento.get("published_at")).isNull();

        // Un evento descartado no se reintenta: no bloquea la cola.
        assertThat(dispatcher.despachar()).isZero();
    }

    private Long registrar(String tipo) {
        return transacciones.execute(estado -> {
            outbox.registrar(new EventoDominio("prueba", 1L, tipo, Map.of("origen", "test")));
            return jdbc.queryForObject(
                    "SELECT id FROM outbox_event WHERE aggregate_type = 'prueba' ORDER BY id DESC LIMIT 1", Long.class);
        });
    }

    private Map<String, Object> estadoDe(Long id) {
        return jdbc.queryForMap("SELECT status, attempts, published_at, last_error FROM outbox_event WHERE id = ?", id);
    }
}
