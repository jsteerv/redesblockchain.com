package com.redesblockchain;

import com.jayway.jsonpath.JsonPath;
import com.redesblockchain.modules.content.application.ArticuloNuevo;
import com.redesblockchain.modules.content.application.ArticleService;
import com.redesblockchain.modules.taxonomy.application.CategoriaRequest;
import com.redesblockchain.modules.taxonomy.application.TaxonomyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** API de categorias y etiquetas: listado, alta, edicion y borrado (solo ADMIN). */
class TaxonomiaApiTest extends ApiTest {

    private static final String CATEGORIA = """
            {"name": "Consenso", "slug": "consenso"}
            """;
    // Un nombre que no existe en el contenido del sitio: si coincidiera, el alta devolveria 409.
    private static final String ETIQUETA = """
            {"name": "Mempool", "slug": "mempool"}
            """;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private TaxonomyService taxonomia;

    @Autowired
    private ArticleService articulos;

    @Autowired
    private PlatformTransactionManager gestorTransacciones;

    @Test
    void shouldListarLasCategoriasDelSitioWhenSePideElListado() throws Exception {
        mockMvc.perform(get("/api/v1/categorias").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(5)))
            .andExpect(jsonPath("$[0].id").isNumber())
            .andExpect(jsonPath("$[0].name").value("Fundamentos"));
    }

    @Test
    void shouldCrearYEditarUnaCategoriaWhenLosDatosSonValidos() throws Exception {
        MvcResult creada = mockMvc.perform(post("/api/v1/categorias").with(comoEditor()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(CATEGORIA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug").value("consenso"))
                .andReturn();
        Long id = idDe(creada);

        mockMvc.perform(put("/api/v1/categorias/" + id).with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Consenso y mineria\", \"slug\": \"consenso-y-mineria\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Consenso y mineria"))
            .andExpect(jsonPath("$.slug").value("consenso-y-mineria"));
    }

    @Test
    void shouldDevolver409WhenElSlugDeLaCategoriaEstaRepetido() throws Exception {
        mockMvc.perform(post("/api/v1/categorias").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(CATEGORIA))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/categorias").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(CATEGORIA))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("SLUG_DUPLICADO"));
    }

    @Test
    void shouldDevolver400WhenElSlugNoEsKebabCase() throws Exception {
        mockMvc.perform(post("/api/v1/categorias").with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\": \"Consenso\", \"slug\": \"Consenso\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[?(@.field == 'slug')].message")
                    .value(hasItem("solo admite minúsculas, números y guiones (kebab-case)")));
    }

    @Test
    void shouldEliminarLaCategoriaWhenElUsuarioEsAdmin() throws Exception {
        MvcResult creada = mockMvc.perform(post("/api/v1/categorias").with(comoEditor()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(CATEGORIA))
                .andExpect(status().isCreated())
                .andReturn();
        Long id = idDe(creada);

        mockMvc.perform(delete("/api/v1/categorias/" + id).with(comoAdmin()).with(csrf()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/categorias").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].slug").value(not(hasItem("consenso"))));
    }

    /**
     * Borrar una categoria en uso deja sus articulos sin categoria (ON DELETE SET NULL).
     * Cada paso va en su propia transaccion, como en produccion: en la misma sesion de
     * Hibernate el articulo seguiria apuntando a la categoria borrada y el flush fallaria.
     */
    @Test
    void shouldDejarLosArticulosSinCategoriaWhenSeEliminaUnaCategoriaEnUso() {
        String slug = "consenso-" + UUID.randomUUID();
        Long categoriaId = enTransaccionPropia(estado -> taxonomia.crearCategoria(
                new CategoriaRequest("Consenso", slug), admin().getId()).id());
        Long articuloId = enTransaccionPropia(estado -> articulos.crear(new ArticuloNuevo(
                "Consenso", slug + "-articulo", "Resumen.", "Cuerpo.", categoriaId, null), admin().getId()).id());

        try {
            enTransaccionPropia(estado -> {
                taxonomia.eliminarCategoria(categoriaId, admin().getId());
                return null;
            });

            assertThat(jdbc.queryForObject("SELECT category_id FROM article WHERE id = ?", Long.class, articuloId))
                    .isNull();
        } finally {
            // La limpieza se confirma en su propia transaccion: si fuera en la del test,
            // el rollback final la desaria y el articulo quedaria en la base.
            enTransaccionPropia(estado -> jdbc.update("DELETE FROM article WHERE id = ?", articuloId));
            enTransaccionPropia(estado -> jdbc.update("DELETE FROM category WHERE id = ?", categoriaId));
        }
    }

    private <T> T enTransaccionPropia(TransactionCallback<T> accion) {
        TransactionTemplate plantilla = new TransactionTemplate(gestorTransacciones);
        plantilla.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return plantilla.execute(accion);
    }

    @Test
    void shouldCrearEditarYEliminarUnaEtiquetaWhenElUsuarioEsAdmin() throws Exception {
        MvcResult creada = mockMvc.perform(post("/api/v1/etiquetas").with(comoEditor()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(ETIQUETA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug").value("mempool"))
                .andReturn();
        Long id = idDe(creada);

        mockMvc.perform(put("/api/v1/etiquetas/" + id).with(comoEditor()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"PoW\", \"slug\": \"pow\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("PoW"));

        mockMvc.perform(delete("/api/v1/etiquetas/" + id).with(comoAdmin()).with(csrf()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/etiquetas").with(comoEditor()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].slug").value(not(hasItem("pow"))));
    }

    @Test
    void shouldDevolver404WhenLaEtiquetaNoExiste() throws Exception {
        mockMvc.perform(delete("/api/v1/etiquetas/999999").with(comoAdmin()).with(csrf()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }
}
