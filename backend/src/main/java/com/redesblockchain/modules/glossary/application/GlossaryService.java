package com.redesblockchain.modules.glossary.application;

import com.redesblockchain.modules.glossary.domain.GlossaryTerm;
import com.redesblockchain.modules.glossary.infrastructure.GlossaryTermRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class GlossaryService {

    private final GlossaryTermRepository repository;

    public GlossaryService(GlossaryTermRepository repository) {
        this.repository = repository;
    }

    /**
     * Terminos ordenados alfabeticamente en espanol y agrupados por inicial. El orden lo
     * pone Java y no la base de datos: la colacion de cada PostgreSQL es distinta y los
     * acentos quedarian en un orden diferente en cada entorno.
     */
    @Transactional(readOnly = true)
    public GlosarioVista listar() {
        Collator colacion = Collator.getInstance(Locale.of("es"));
        List<GlossaryTermView> terminos = repository.findAll().stream()
                .sorted(Comparator.comparing(GlossaryTerm::getTerm, colacion))
                .map(GlossaryService::vista)
                .toList();

        Map<String, List<GlossaryTermView>> porInicial = new LinkedHashMap<>();
        terminos.forEach(termino -> porInicial.computeIfAbsent(termino.inicial(), clave -> new ArrayList<>())
                .add(termino));
        List<GlosarioVista.Grupo> grupos = porInicial.entrySet().stream()
                .map(entrada -> new GlosarioVista.Grupo(entrada.getKey(), List.copyOf(entrada.getValue())))
                .toList();
        return new GlosarioVista(List.copyOf(porInicial.keySet()), grupos);
    }

    private static GlossaryTermView vista(GlossaryTerm termino) {
        return new GlossaryTermView(termino.getTerm(), termino.getSlug(), termino.getDefinition(),
                inicial(termino.getTerm()));
    }

    /** Primera letra del termino en mayuscula: el grupo en el que se muestra. */
    private static String inicial(String termino) {
        int primerCaracter = termino.codePointAt(0);
        return new String(Character.toChars(primerCaracter)).toUpperCase(Locale.ROOT);
    }
}
