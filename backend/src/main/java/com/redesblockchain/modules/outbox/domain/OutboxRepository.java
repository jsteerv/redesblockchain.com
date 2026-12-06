package com.redesblockchain.modules.outbox.domain;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de persistencia del outbox. Lo implementa la infraestructura; el dominio y los
 * casos de uso solo conocen esta interfaz.
 */
public interface OutboxRepository {

    void guardar(OutboxEvent evento);

    Optional<OutboxEvent> buscarPorId(Long id);

    /** Igual que {@link #buscarPorId(Long)}, pero bloqueando la fila hasta que acabe la transaccion. */
    Optional<OutboxEvent> buscarPorIdConBloqueo(Long id);

    /** Identificadores de los eventos pendientes, del mas antiguo al mas reciente. */
    List<Long> idsPendientes(int limite);

    /** Ultimos eventos registrados, del mas reciente al mas antiguo. */
    List<OutboxEvent> ultimos(int limite);

    long contarPorEstado(EstadoEvento estado);
}
