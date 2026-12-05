package com.redesblockchain.modules.glossary.infrastructure;

import com.redesblockchain.modules.glossary.domain.GlossaryTerm;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GlossaryTermRepository extends JpaRepository<GlossaryTerm, Long> {
}
