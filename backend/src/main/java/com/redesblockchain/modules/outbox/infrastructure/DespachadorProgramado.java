package com.redesblockchain.modules.outbox.infrastructure;

import com.redesblockchain.modules.outbox.application.OutboxDispatcher;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Reloj del dispatcher: lanza una pasada cada cierto tiempo. Los tests lo apagan
 * ({@code app.outbox.programado=false}) y llaman al dispatcher a mano, sin esperas.
 */
@Component
@ConditionalOnProperty(name = "app.outbox.programado", havingValue = "true", matchIfMissing = true)
public class DespachadorProgramado {

    private final OutboxDispatcher dispatcher;

    public DespachadorProgramado(OutboxDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @Scheduled(fixedDelayString = "${app.outbox.intervalo-ms:5000}")
    public void despacharPendientes() {
        dispatcher.despachar();
    }
}
