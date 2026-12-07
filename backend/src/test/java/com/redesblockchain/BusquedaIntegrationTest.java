package com.redesblockchain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.redesblockchain.modules.content.application.ArticuloNuevo;
import com.redesblockchain.modules.content.application.ArticleService;
import com.redesblockchain.modules.content.domain.Article;
import com.redesblockchain.modules.content.infrastructure.ArticleRepository;
import com.redesblockchain.modules.search.application.SearchResult;
import com.redesblockchain.modules.search.application.SearchService;
import com.redesblockchain.shared.application.Pagina;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Busqueda de texto completo (tsvector + GIN) contra PostgreSQL real.
 * Cada test crea sus propios articulos con una palabra que no esta en el contenido del sitio.
 */
@Transactional
class BusquedaIntegrationTest extends IntegrationTest {

    private static final String SLUG_CONSENSO =
            "consenso-como-se-ponen-de-acuerdo-los-nodos-sin-un-jefe";
    private static final Instant AHORA = Instant.parse("2026-12-05T10:00:00Z");
    private static final String IP = "203.0.113.30";

    @Autowired
    private SearchService busqueda;

    @Autowired
    private ArticleService articulos;

    @Autowired
    private ArticleRepository repository;

    @Test
    void shouldOrdenarPorRelevanciaWhenHayCoincidenciaEnTituloYEnCuerpo() {
        publicar("Zafiro brillante", "zafiro-brillante", "Un mineral.", "Un mineral.");
        publicar("Mineral común", "mineral-comun", "Otro mineral.", "El zafiro es un mineral.");

        Pagina<SearchResult> resultados = busqueda.buscar("zafiro", 0, IP);

        assertThat(resultados.totalElementos()).isEqualTo(2);
        assertThat(resultados.contenido()).extracting(SearchResult::titulo)
                .containsExactly("Zafiro brillante", "Mineral común");
        assertThat(resultados.contenido().get(0).relevancia())
                .isGreaterThan(resultados.contenido().get(1).relevancia());
    }

    @Test
    void shouldExcluirBorradoresWhenSeBusca() {
        articulos.crear(new ArticuloNuevo("Zafiro en borrador", "zafiro-borrador", "Resumen.", "zafiro",
                null, null), null);

        Pagina<SearchResult> resultados = busqueda.buscar("zafiro", 0, IP);

        assertThat(resultados.totalElementos()).isZero();
    }

    @Test
    void shouldDevolverCeroResultadosWhenNoHayCoincidencias() {
        Pagina<SearchResult> resultados = busqueda.buscar("palabraquenoexiste", 0, IP);

        assertThat(resultados.totalElementos()).isZero();
        assertThat(resultados.contenido()).isEmpty();
    }

    @Test
    void shouldEncontrarElArticuloWhenLaConsultaNoLlevaTildes() {
        Pagina<SearchResult> resultados = busqueda.buscar("participacion", 0, IP);

        assertThat(resultados.contenido()).extracting(SearchResult::slug).contains(SLUG_CONSENSO);
    }

    @Test
    void shouldEncontrarElArticuloWhenLaConsultaLlevaTildes() {
        Pagina<SearchResult> resultados = busqueda.buscar("participación", 0, IP);

        assertThat(resultados.contenido()).extracting(SearchResult::slug).contains(SLUG_CONSENSO);
    }

    @Test
    void shouldMostrarLosResultadosWhenSeBuscaDesdeLaRuta() throws Exception {
        mockMvc.perform(get("/buscar").param("q", "participacion"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("resultado(s) para «participacion»")))
            .andExpect(content().string(containsString("Consenso: cómo se ponen de acuerdo")));
    }

    @Test
    void shouldPedirUnaConsultaWhenLaBusquedaEstaVacia() throws Exception {
        mockMvc.perform(get("/buscar"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Escribe una o varias palabras")));
    }

    @Test
    void shouldInformarDeQueNoHayResultadosWhenLaConsultaNoCoincide() throws Exception {
        mockMvc.perform(get("/buscar").param("q", "palabraquenoexiste"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("No hay resultados para «palabraquenoexiste»")));
    }

    /**
     * Guarda con flush: la busqueda lee con SQL nativo y no pasa por Hibernate, asi que
     * el estado PUBLICADO tiene que estar ya en la base de datos y no en la sesion de JPA.
     */
    private void publicar(String titulo, String slug, String resumen, String cuerpo) {
        Article articulo = new Article(titulo, slug, resumen, cuerpo, AHORA);
        articulo.publicar(AHORA);
        repository.saveAndFlush(articulo);
    }

    @Test
    void shouldDevolver429WhenLaIpSuperaElLimiteDeBusquedas() throws Exception {
        for (int busqueda = 0; busqueda < SearchService.MAX_BUSQUEDAS_POR_IP; busqueda++) {
            mockMvc.perform(get("/buscar").param("q", "liquidacion").with(desde("203.0.113.31")))
                .andExpect(status().isOk());
        }

        mockMvc.perform(get("/buscar").param("q", "liquidacion").with(desde("203.0.113.31")))
            .andExpect(status().isTooManyRequests());
    }

    private static RequestPostProcessor desde(String ip) {
        return peticion -> {
            peticion.setRemoteAddr(ip);
            return peticion;
        };
    }
}
