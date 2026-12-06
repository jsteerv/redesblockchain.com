package com.redesblockchain.modules.outbox.infrastructure;

import com.redesblockchain.modules.outbox.domain.EstadoEvento;
import com.redesblockchain.modules.outbox.domain.OutboxEvent;
import com.redesblockchain.modules.outbox.domain.OutboxRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Adaptador de persistencia del outbox: traduce el puerto del dominio a Spring Data. */
@Repository
public class JpaOutboxRepository implements OutboxRepository {

    private final OutboxJpaRepository jpa;

    public JpaOutboxRepository(OutboxJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void guardar(OutboxEvent evento) {
        jpa.save(evento);
    }

    @Override
    public Optional<OutboxEvent> buscarPorId(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Optional<OutboxEvent> buscarPorIdConBloqueo(Long id) {
        return jpa.findByIdForUpdate(id);
    }

    @Override
    public List<Long> idsPendientes(int limite) {
        return jpa.findIdsByStatus(EstadoEvento.PENDIENTE, PageRequest.of(0, limite));
    }

    @Override
    public List<OutboxEvent> ultimos(int limite) {
        return jpa.findAllByOrderByCreatedAtDescIdDesc(PageRequest.of(0, limite));
    }

    @Override
    public long contarPorEstado(EstadoEvento estado) {
        return jpa.countByStatus(estado);
    }
}
