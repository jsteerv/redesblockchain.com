package com.redesblockchain.modules.taxonomy.application;

import com.redesblockchain.modules.taxonomy.domain.Category;
import com.redesblockchain.modules.taxonomy.domain.Tag;
import com.redesblockchain.modules.taxonomy.infrastructure.CategoryRepository;
import com.redesblockchain.modules.taxonomy.infrastructure.TagRepository;
import com.redesblockchain.shared.audit.AuditService;
import com.redesblockchain.shared.domain.Conflicto;
import com.redesblockchain.shared.domain.RecursoNoEncontrado;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Casos de uso de categorias y etiquetas: lectura del sitio publico y gestion del panel. */
@Service
public class TaxonomyService {

    private static final String ENTIDAD_CATEGORIA = "category";
    private static final String ENTIDAD_ETIQUETA = "tag";

    private final CategoryRepository categorias;
    private final TagRepository etiquetas;
    private final AuditService auditoria;

    public TaxonomyService(CategoryRepository categorias, TagRepository etiquetas, AuditService auditoria) {
        this.categorias = categorias;
        this.etiquetas = etiquetas;
        this.auditoria = auditoria;
    }

    // ---------- Lectura del sitio publico ----------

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

    // ---------- Panel: consulta ----------

    @Transactional(readOnly = true)
    public List<TaxonomiaDto> categorias() {
        return categorias.findAll(Sort.by("name")).stream().map(TaxonomiaDto::de).toList();
    }

    @Transactional(readOnly = true)
    public List<TaxonomiaDto> etiquetas() {
        return etiquetas.findAll(Sort.by("name")).stream().map(TaxonomiaDto::de).toList();
    }

    /** Entidad de categoria para que el modulo de contenido la asigne a un articulo. */
    @Transactional(readOnly = true)
    public Category obtenerCategoria(Long id) {
        return categorias.findById(id)
                .orElseThrow(() -> new RecursoNoEncontrado(ENTIDAD_CATEGORIA, String.valueOf(id)));
    }

    /** Entidades de etiqueta para asignarlas a un articulo. Falla si alguna no existe. */
    @Transactional(readOnly = true)
    public List<Tag> obtenerEtiquetas(Collection<Long> ids) {
        List<Tag> encontradas = etiquetas.findAllById(ids);
        if (encontradas.size() != ids.stream().distinct().count()) {
            throw new RecursoNoEncontrado(ENTIDAD_ETIQUETA, "una de las solicitadas");
        }
        return encontradas;
    }

    // ---------- Panel: escritura ----------

    @Transactional
    public TaxonomiaDto crearCategoria(CategoriaRequest datos, Long actorId) {
        comprobarSlugLibre(categorias.existsBySlug(datos.slug()), ENTIDAD_CATEGORIA, datos.slug());
        Category categoria = categorias.save(new Category(datos.name(), datos.slug()));
        TaxonomiaDto creada = TaxonomiaDto.de(categoria);
        auditoria.registrar(actorId, "CATEGORY_CREATED", ENTIDAD_CATEGORIA, creada.id(), null, creada);
        return creada;
    }

    @Transactional
    public TaxonomiaDto editarCategoria(Long id, CategoriaRequest datos, Long actorId) {
        Category categoria = obtenerCategoria(id);
        if (!categoria.getSlug().equals(datos.slug())) {
            comprobarSlugLibre(categorias.existsBySlug(datos.slug()), ENTIDAD_CATEGORIA, datos.slug());
        }
        TaxonomiaDto antes = TaxonomiaDto.de(categoria);
        categoria.editar(datos.name(), datos.slug());
        TaxonomiaDto despues = TaxonomiaDto.de(categoria);
        auditoria.registrar(actorId, "CATEGORY_UPDATED", ENTIDAD_CATEGORIA, id, antes, despues);
        return despues;
    }

    /** Los articulos de la categoria se quedan sin categoria (ON DELETE SET NULL). */
    @Transactional
    public void eliminarCategoria(Long id, Long actorId) {
        Category categoria = obtenerCategoria(id);
        auditoria.registrar(actorId, "CATEGORY_DELETED", ENTIDAD_CATEGORIA, id, TaxonomiaDto.de(categoria), null);
        categorias.delete(categoria);
    }

    @Transactional
    public TaxonomiaDto crearEtiqueta(EtiquetaRequest datos, Long actorId) {
        comprobarSlugLibre(etiquetas.existsBySlug(datos.slug()), ENTIDAD_ETIQUETA, datos.slug());
        Tag etiqueta = etiquetas.save(new Tag(datos.name(), datos.slug()));
        TaxonomiaDto creada = TaxonomiaDto.de(etiqueta);
        auditoria.registrar(actorId, "TAG_CREATED", ENTIDAD_ETIQUETA, creada.id(), null, creada);
        return creada;
    }

    @Transactional
    public TaxonomiaDto editarEtiqueta(Long id, EtiquetaRequest datos, Long actorId) {
        Tag etiqueta = etiquetas.findById(id)
                .orElseThrow(() -> new RecursoNoEncontrado(ENTIDAD_ETIQUETA, String.valueOf(id)));
        if (!etiqueta.getSlug().equals(datos.slug())) {
            comprobarSlugLibre(etiquetas.existsBySlug(datos.slug()), ENTIDAD_ETIQUETA, datos.slug());
        }
        TaxonomiaDto antes = TaxonomiaDto.de(etiqueta);
        etiqueta.editar(datos.name(), datos.slug());
        TaxonomiaDto despues = TaxonomiaDto.de(etiqueta);
        auditoria.registrar(actorId, "TAG_UPDATED", ENTIDAD_ETIQUETA, id, antes, despues);
        return despues;
    }

    /** La etiqueta desaparece de los articulos que la llevaban (ON DELETE CASCADE). */
    @Transactional
    public void eliminarEtiqueta(Long id, Long actorId) {
        Tag etiqueta = etiquetas.findById(id)
                .orElseThrow(() -> new RecursoNoEncontrado(ENTIDAD_ETIQUETA, String.valueOf(id)));
        auditoria.registrar(actorId, "TAG_DELETED", ENTIDAD_ETIQUETA, id, TaxonomiaDto.de(etiqueta), null);
        etiquetas.delete(etiqueta);
    }

    private static void comprobarSlugLibre(boolean existe, String entidad, String slug) {
        if (existe) {
            throw new Conflicto("SLUG_DUPLICADO", "Ya existe una " + entidad + " con el slug " + slug);
        }
    }

    private static TaxonomiaView vista(Category categoria) {
        return new TaxonomiaView(categoria.getName(), categoria.getSlug());
    }

    private static TaxonomiaView vista(Tag etiqueta) {
        return new TaxonomiaView(etiqueta.getName(), etiqueta.getSlug());
    }
}
