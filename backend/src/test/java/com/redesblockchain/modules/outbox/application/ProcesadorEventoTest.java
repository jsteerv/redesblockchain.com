package com.redesblockchain.modules.outbox.application;

import com.redesblockchain.RelojMutable;
import com.redesblockchain.modules.outbox.domain.EventoDominio;
import com.redesblockchain.modules.outbox.domain.EstadoEvento;
import com.redesblockchain.modules.outbox.domain.OutboxEvent;
import com.redesblockchain.modules.outbox.domain.OutboxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProcesadorEventoTest {

    private static final Instant AHORA = Instant.parse("2026-12-06T10:00:00Z");
    private static final EventoDominio EVENTO =
            new EventoDominio("article", 7L, "articulo.publicado", Map.of("slug", "bitcoin"));

    @Mock
    private OutboxRepository repository;

    private final List<EventoDominio> recibidos = new ArrayList<>();
    private final ManejadorEvento admite = manejador(true, null);
    private final ManejadorEvento noAdmite = manejador(false, null);
    private final ManejadorEvento falla = manejador(true, new IllegalStateException("caida del manejador"));

    private ProcesadorEvento procesador;

    @BeforeEach
    void crearProcesador() {
        procesador = new ProcesadorEvento(repository, new RelojMutable(AHORA));
        recibidos.clear();
    }

    private ManejadorEvento manejador(boolean admite, RuntimeException fallo) {
        return new ManejadorEvento() {
            @Override
            public boolean admite(String tipo) {
                return admite;
            }

            @Override
            public void manejar(EventoDominio evento) {
                if (fallo != null) {
                    throw fallo;
                }
                recibidos.add(evento);
            }
        };
    }

    private OutboxEvent pendiente() {
        return OutboxEvent.pendiente(EVENTO, Map.of("slug", "bitcoin"), AHORA);
    }

    @Test
    void shouldEntregarYMarcarWhenElEventoEstaPendiente() {
        OutboxEvent evento = pendiente();
        when(repository.buscarPorIdConBloqueo(1L)).thenReturn(Optional.of(evento));

        assertThat(procesador.procesar(1L, List.of(admite, noAdmite))).isTrue();

        assertThat(recibidos).containsExactly(EVENTO);
        assertThat(evento.getStatus()).isEqualTo(EstadoEvento.PUBLICADO);
        assertThat(evento.getPublishedAt()).isEqualTo(AHORA);
    }

    @Test
    void shouldNoEntregarWhenElEventoYaEstaPublicado() {
        OutboxEvent evento = pendiente();
        evento.marcarPublicado(AHORA);
        when(repository.buscarPorIdConBloqueo(1L)).thenReturn(Optional.of(evento));

        assertThat(procesador.procesar(1L, List.of(admite))).isFalse();

        assertThat(recibidos).isEmpty();
    }

    @Test
    void shouldNoEntregarWhenElEventoNoExiste() {
        when(repository.buscarPorIdConBloqueo(1L)).thenReturn(Optional.empty());

        assertThat(procesador.procesar(1L, List.of(admite))).isFalse();

        assertThat(recibidos).isEmpty();
    }

    @Test
    void shouldDejarloPendienteWhenElManejadorFalla() {
        OutboxEvent evento = pendiente();
        when(repository.buscarPorIdConBloqueo(1L)).thenReturn(Optional.of(evento));

        assertThatThrownBy(() -> procesador.procesar(1L, List.of(falla)))
                .isInstanceOf(IllegalStateException.class);

        // En la transaccion real el cambio se revierte; aqui basta con que no se marque.
        assertThat(evento.getStatus()).isEqualTo(EstadoEvento.PENDIENTE);
        assertThat(evento.getPublishedAt()).isNull();
    }
}
