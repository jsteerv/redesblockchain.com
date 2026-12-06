package com.redesblockchain.modules.content.domain;

import com.redesblockchain.shared.domain.Conflicto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArticleTest {

    private static final Instant AHORA = Instant.parse("2026-12-03T10:00:00Z");

    private static Article borrador() {
        return new Article("Titulo", "slug", "Resumen", "# Contenido", AHORA);
    }

    private static Article publicado() {
        Article articulo = borrador();
        articulo.publicar(AHORA.plusSeconds(60));
        return articulo;
    }

    private static Article archivado() {
        Article articulo = publicado();
        articulo.archivar(AHORA.plusSeconds(120));
        return articulo;
    }

    @Test
    @DisplayName("Un articulo nuevo nace como borrador y sin fecha de publicacion")
    void nuevoArticuloEsBorrador() {
        Article article = borrador();

        assertThat(article.getStatus()).isEqualTo(ArticleStatus.BORRADOR);
        assertThat(article.getPublishedAt()).isNull();
        assertThat(article.getCreatedAt()).isEqualTo(AHORA);
    }

    @Test
    @DisplayName("Publicar fija la fecha y el estado")
    void publicarFijaEstadoYFecha() {
        Article article = borrador();

        article.publicar(AHORA.plusSeconds(60));

        assertThat(article.getStatus()).isEqualTo(ArticleStatus.PUBLICADO);
        assertThat(article.getPublishedAt()).isEqualTo(AHORA.plusSeconds(60));
    }

    @Test
    @DisplayName("Editar no cambia el estado ni la fecha de publicacion")
    void editarNoCambiaLaPublicacion() {
        Article article = publicado();

        article.editar("Otro titulo", "otro-slug", "Otro resumen", "# Otro contenido", AHORA.plusSeconds(180));

        assertThat(article.getTitle()).isEqualTo("Otro titulo");
        assertThat(article.getSlug()).isEqualTo("otro-slug");
        assertThat(article.getStatus()).isEqualTo(ArticleStatus.PUBLICADO);
        assertThat(article.getPublishedAt()).isEqualTo(AHORA.plusSeconds(60));
    }

    @Test
    void shouldArchivarWhenEstaPublicado() {
        Article article = publicado();

        article.archivar(AHORA.plusSeconds(120));

        assertThat(article.getStatus()).isEqualTo(ArticleStatus.ARCHIVADO);
        assertThat(article.getPublishedAt()).isEqualTo(AHORA.plusSeconds(60));
    }

    @Test
    void shouldVolverABorradorWhenSeDesarchiva() {
        Article article = archivado();

        article.desarchivar(AHORA.plusSeconds(180));

        assertThat(article.getStatus()).isEqualTo(ArticleStatus.BORRADOR);
        assertThat(article.getPublishedAt()).isNull();
        assertThat(article.getUpdatedAt()).isEqualTo(AHORA.plusSeconds(180));
    }

    @Test
    void shouldPermitirVolverAPublicarWhenSeDesarchivaYSePublica() {
        Article article = archivado();
        article.desarchivar(AHORA.plusSeconds(180));

        article.publicar(AHORA.plusSeconds(240));

        assertThat(article.getStatus()).isEqualTo(ArticleStatus.PUBLICADO);
        assertThat(article.getPublishedAt()).isEqualTo(AHORA.plusSeconds(240));
    }

    @Test
    void shouldLanzarConflictoWhenSePublicaUnoYaPublicado() {
        assertThatThrownBy(() -> publicado().publicar(AHORA.plusSeconds(120)))
                .isInstanceOf(Conflicto.class)
                .hasMessageContaining("PUBLICADO");
    }

    @Test
    void shouldLanzarConflictoWhenSePublicaUnoArchivado() {
        assertThatThrownBy(() -> archivado().publicar(AHORA.plusSeconds(180)))
                .isInstanceOf(Conflicto.class)
                .hasMessageContaining("desarchivalo antes");
    }

    @Test
    void shouldLanzarConflictoWhenSeArchivaUnBorrador() {
        assertThatThrownBy(() -> borrador().archivar(AHORA.plusSeconds(60)))
                .isInstanceOf(Conflicto.class)
                .hasMessageContaining("BORRADOR");
    }

    @Test
    void shouldLanzarConflictoWhenSeDesarchivaUnBorrador() {
        assertThatThrownBy(() -> borrador().desarchivar(AHORA.plusSeconds(60)))
                .isInstanceOf(Conflicto.class)
                .hasMessageContaining("BORRADOR");
    }

    @Test
    void shouldLanzarConflictoWhenSeEditaUnoArchivado() {
        assertThatThrownBy(() -> archivado().editar("Otro", "otro", null, "# Otro", AHORA.plusSeconds(180)))
                .isInstanceOf(Conflicto.class)
                .hasMessageContaining("desarchivalo antes");
    }
}
