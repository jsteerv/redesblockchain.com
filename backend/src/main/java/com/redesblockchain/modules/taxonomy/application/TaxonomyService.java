package com.redesblockchain.modules.taxonomy.application;

import com.redesblockchain.modules.taxonomy.domain.Category;
import com.redesblockchain.modules.taxonomy.domain.Tag;
import com.redesblockchain.modules.taxonomy.infrastructure.CategoryRepository;
import com.redesblockchain.modules.taxonomy.infrastructure.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TaxonomyService {

    private final CategoryRepository categorias;
    private final TagRepository etiquetas;

    public TaxonomyService(CategoryRepository categorias, TagRepository etiquetas) {
        this.categorias = categorias;
        this.etiquetas = etiquetas;
    }

    @Transactional(readOnly = true)
    public List<TaxonomiaView> listarCategorias() {
        return categorias.findAll().stream().map(TaxonomyService::vista).toList();
    }

    @Transactional(readOnly = true)
    public List<TaxonomiaView> listarEtiquetas() {
        return etiquetas.findAll().stream().map(TaxonomyService::vista).toList();
    }

    @Transactional(readOnly = true)
    public Optional<TaxonomiaView> buscarCategoria(String slug) {
        return categorias.findBySlug(slug).map(TaxonomyService::vista);
    }

    @Transactional(readOnly = true)
    public Optional<TaxonomiaView> buscarEtiqueta(String slug) {
        return etiquetas.findBySlug(slug).map(TaxonomyService::vista);
    }

    private static TaxonomiaView vista(Category categoria) {
        return new TaxonomiaView(categoria.getName(), categoria.getSlug());
    }

    private static TaxonomiaView vista(Tag etiqueta) {
        return new TaxonomiaView(etiqueta.getName(), etiqueta.getSlug());
    }
}
