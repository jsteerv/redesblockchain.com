package com.redesblockchain.modules.glossary.application;

import com.redesblockchain.modules.glossary.domain.GlossaryTerm;
import com.redesblockchain.modules.glossary.infrastructure.GlossaryTermRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class GlossaryService {

    private final GlossaryTermRepository repository;

    public GlossaryService(GlossaryTermRepository repository) {
        this.repository = repository;
    }

    /**
     * Terminos ordenados alfabeticamente en espanol. El orden lo pone Java y no la
     * base de datos: la colacion de cada PostgreSQL es distinta y los acentos
     * quedarian en un orden diferente en cada entorno.
     */
    @Transactional(readOnly = true)
    public List<GlossaryTermView> listar() {
        Collator colacion = Collator.getInstance(Locale.of("es"));
        return repository.findAll().stream()
                .sorted(Comparator.comparing(GlossaryTerm::getTerm, colacion))
                .map(GlossaryService::vista)
                .toList();
    }

    private static GlossaryTermView vista(GlossaryTerm termino) {
        return new GlossaryTermView(termino.getTerm(), termino.getSlug(), termino.getDefinition());
    }
}
