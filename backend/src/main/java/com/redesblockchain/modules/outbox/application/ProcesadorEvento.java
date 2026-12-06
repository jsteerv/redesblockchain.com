package com.redesblockchain.modules.outbox.application;

import com.redesblockchain.modules.outbox.domain.OutboxEvent;
import com.redesblockchain.modules.outbox.domain.OutboxRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

/**
 * Entrega de un evento: lo bloquea, se lo pasa a los manejadores que lo admiten y lo
 * marca como publicado. Todo en una transaccion: si un manejador falla, el evento sigue
 * pendiente y se vuelve a intentar.
 */
@Service
public class ProcesadorEvento {

    private final OutboxRepository repository;
    private final Clock clock;

    public ProcesadorEvento(OutboxRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /**
     * @return true si el evento se ha entregado; false si no existe o ya lo habia
     *         entregado otro despachador
     */
    @Transactional
    public boolean procesar(Long id, List<ManejadorEvento> manejadores) {
        Optional<OutboxEvent> encontrado = repository.buscarPorIdConBloqueo(id);
        if (encontrado.isEmpty() || !encontrado.get().pendiente()) {
            return false;
        }
        OutboxEvent evento = encontrado.get();
        for (ManejadorEvento manejador : manejadores) {
            if (manejador.admite(evento.getType())) {
                manejador.manejar(evento.evento());
            }
        }
        evento.marcarPublicado(clock.instant());
        return true;
    }
}
