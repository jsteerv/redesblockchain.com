package com.redesblockchain.shared.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<AuditEntry, Long> {

    /** Listado del panel: la accion mas reciente primero (indice idx_audit_created). */
    Page<AuditEntry> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
