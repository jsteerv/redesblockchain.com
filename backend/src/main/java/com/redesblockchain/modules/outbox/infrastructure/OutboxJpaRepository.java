package com.redesblockchain.modules.outbox.infrastructure;

import com.redesblockchain.modules.outbox.domain.EstadoEvento;
import com.redesblockchain.modules.outbox.domain.OutboxEvent;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Acceso a la tabla outbox_event con Spring Data. Lo envuelve {@link JpaOutboxRepository}. */
public interface OutboxJpaRepository extends JpaRepository<OutboxEvent, Long> {

    /** Cola del dispatcher: pendientes del mas antiguo al mas reciente (idx_outbox_status). */
    @Query("SELECT e.id FROM OutboxEvent e WHERE e.status = :estado ORDER BY e.createdAt ASC, e.id ASC")
    List<Long> findIdsByStatus(@Param("estado") EstadoEvento estado, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM OutboxEvent e WHERE e.id = :id")
    Optional<OutboxEvent> findByIdForUpdate(@Param("id") Long id);

    List<OutboxEvent> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);

    long countByStatus(EstadoEvento estado);
}
