package com.redesblockchain.modules.outbox.application;

import com.redesblockchain.modules.outbox.domain.OutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Recorre los eventos pendientes y los entrega, cada uno en su propia transaccion: el
 * fallo de uno no impide entregar los demas.
 */
@Service
public class OutboxDispatcher {

    /** Eventos que se intentan entregar en cada pasada. */
    private static final int LOTE = 50;

    private static final Logger LOG = LoggerFactory.getLogger(OutboxDispatcher.class);

    private final OutboxRepository repository;
    private final ProcesadorEvento procesador;
    private final OutboxService outbox;
    private final List<ManejadorEvento> manejadores;

    public OutboxDispatcher(OutboxRepository repository, ProcesadorEvento procesador, OutboxService outbox,
                            List<ManejadorEvento> manejadores) {
        this.repository = repository;
        this.procesador = procesador;
        this.outbox = outbox;
        this.manejadores = manejadores;
    }

    /**
     * @return cuantos eventos se han entregado en esta pasada
     */
    public int despachar() {
        int entregados = 0;
        for (Long id : repository.idsPendientes(LOTE)) {
            try {
                if (procesador.procesar(id, manejadores)) {
                    entregados++;
                }
            } catch (RuntimeException ex) {
                LOG.warn("No se pudo entregar el evento {}: {}", id, ex.toString());
                registrarFallo(id, ex);
            }
        }
        return entregados;
    }

    private void registrarFallo(Long id, RuntimeException ex) {
        try {
            outbox.registrarFallo(id, ex.toString());
        } catch (RuntimeException fallo) {
            // Si tampoco se puede anotar el fallo, el evento vuelve a intentarse en la
            // siguiente pasada; no hay nada mas que hacer sin parar el resto del lote.
            LOG.error("No se pudo registrar el fallo del evento {}", id, fallo);
        }
    }
}
