package com.redesblockchain.modules.glossary.application;

import java.util.List;

/**
 * El glosario listo para pintar: los terminos agrupados por inicial, en el orden en
 * que se muestran, y la lista de iniciales para el indice.
 */
public record GlosarioVista(List<String> letras, List<Grupo> grupos) {

    /** Terminos que empiezan por una misma inicial. */
    public record Grupo(String letra, List<GlossaryTermView> terminos) {
    }
}
