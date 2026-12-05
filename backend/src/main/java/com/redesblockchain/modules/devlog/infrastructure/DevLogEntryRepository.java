package com.redesblockchain.modules.devlog.infrastructure;

import com.redesblockchain.modules.devlog.domain.DevLogEntry;
import com.redesblockchain.modules.devlog.domain.DevLogStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DevLogEntryRepository extends JpaRepository<DevLogEntry, Long> {

    /**
     * La pagina del DevLog lista las publicadas de la mas reciente a la mas antigua:
     * es la consulta que cubre el indice parcial idx_devlog_published.
     */
    List<DevLogEntry> findByStatusOrderByExecutedOnDescSessionCodeDesc(DevLogStatus status);
}
