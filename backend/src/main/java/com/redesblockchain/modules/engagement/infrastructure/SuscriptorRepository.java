package com.redesblockchain.modules.engagement.infrastructure;

import com.redesblockchain.modules.engagement.domain.EstadoSuscriptor;
import com.redesblockchain.modules.engagement.domain.Suscriptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SuscriptorRepository extends JpaRepository<Suscriptor, Long> {
    /** Listado del panel: del alta mas reciente a la mas antigua. */
    Page<Suscriptor> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByEstado(EstadoSuscriptor estado);
}
