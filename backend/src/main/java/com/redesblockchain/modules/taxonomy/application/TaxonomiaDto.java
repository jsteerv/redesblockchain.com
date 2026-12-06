package com.redesblockchain.modules.taxonomy.application;

import com.redesblockchain.modules.taxonomy.domain.Category;
import com.redesblockchain.modules.taxonomy.domain.Tag;

/** Categoria o etiqueta tal como la devuelve la API: con su id, para poder asignarla. */
public record TaxonomiaDto(Long id, String name, String slug) {

    public static TaxonomiaDto de(Category categoria) {
        return new TaxonomiaDto(categoria.getId(), categoria.getName(), categoria.getSlug());
    }

    public static TaxonomiaDto de(Tag etiqueta) {
        return new TaxonomiaDto(etiqueta.getId(), etiqueta.getName(), etiqueta.getSlug());
    }
}
