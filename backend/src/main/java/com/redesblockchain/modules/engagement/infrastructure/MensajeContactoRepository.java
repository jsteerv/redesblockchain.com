package com.redesblockchain.modules.engagement.infrastructure;

import com.redesblockchain.modules.engagement.domain.MensajeContacto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MensajeContactoRepository extends JpaRepository<MensajeContacto, Long> {
    /**
     * Bandeja del panel: los mensajes sin archivar, del mas reciente al mas antiguo.
     * Es la consulta que cubre el indice parcial idx_contact_inbox.
     */
    Page<MensajeContacto> findByArchivedAtIsNullOrderByCreatedAtDesc(Pageable pageable);

    /** Historial completo, archivados incluidos. */
    Page<MensajeContacto> findAllByOrderByCreatedAtDesc(Pageable pageable);

    /** Indicador del panel: mensajes sin leer que siguen en la bandeja. */
    long countByReadAtIsNullAndArchivedAtIsNull();
}
