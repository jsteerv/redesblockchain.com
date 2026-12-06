package com.redesblockchain.modules.outbox.application;

import com.redesblockchain.modules.outbox.domain.EventoDominio;
import com.redesblockchain.modules.outbox.domain.OutboxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutboxDispatcherTest {

    @Mock
    private OutboxRepository repository;

    @Mock
    private ProcesadorEvento procesador;

    @Mock
    private OutboxService outbox;

    private final ManejadorEvento manejador = new ManejadorEvento() {
        @Override
        public boolean admite(String tipo) {
            return true;
        }

        @Override
        public void manejar(EventoDominio evento) {
            // No hace nada: en este test se comprueba la orquestacion, no la entrega.
        }
    };

    private OutboxDispatcher dispatcher;

    @BeforeEach
    void crearDispatcher() {
        dispatcher = new OutboxDispatcher(repository, procesador, outbox, List.of(manejador));
    }

    @Test
    void shouldEntregarLosPendientesWhenElDespachadorCorre() {
        when(repository.idsPendientes(50)).thenReturn(List.of(1L, 2L));
        when(procesador.procesar(eq(1L), any())).thenReturn(true);
        when(procesador.procesar(eq(2L), any())).thenReturn(false);

        assertThat(dispatcher.despachar()).isEqualTo(1);

        verify(outbox, never()).registrarFallo(anyLong(), anyString());
    }

    @Test
    void shouldRegistrarElFalloWhenLaEntregaFalla() {
        when(repository.idsPendientes(50)).thenReturn(List.of(1L));
        when(procesador.procesar(eq(1L), any())).thenThrow(new IllegalStateException("caida del manejador"));

        assertThat(dispatcher.despachar()).isZero();

        verify(outbox).registrarFallo(1L, "java.lang.IllegalStateException: caida del manejador");
    }

    @Test
    void shouldSeguirConElLoteWhenUnEventoFalla() {
        when(repository.idsPendientes(50)).thenReturn(List.of(1L, 2L));
        when(procesador.procesar(eq(1L), any())).thenThrow(new IllegalStateException("caida del manejador"));
        when(procesador.procesar(eq(2L), any())).thenReturn(true);

        assertThat(dispatcher.despachar()).isEqualTo(1);

        verify(outbox).registrarFallo(eq(1L), anyString());
        verify(procesador).procesar(eq(2L), any());
    }

    @Test
    void shouldNoPararElLoteWhenNoSePuedeAnotarElFallo() {
        when(repository.idsPendientes(50)).thenReturn(List.of(1L, 2L));
        when(procesador.procesar(eq(1L), any())).thenThrow(new IllegalStateException("caida del manejador"));
        when(procesador.procesar(eq(2L), any())).thenReturn(true);
        doThrow(new IllegalStateException("base de datos no disponible")).when(outbox)
                .registrarFallo(eq(1L), anyString());

        assertThat(dispatcher.despachar()).isEqualTo(1);
    }
}
