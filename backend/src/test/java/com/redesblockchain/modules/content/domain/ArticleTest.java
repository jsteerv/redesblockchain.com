package com.redesblockchain.modules.content.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ArticleTest {

    private static final Instant AHORA = Instant.parse("2026-12-03T10:00:00Z");

    @Test
    @DisplayName("Un articulo nuevo nace como borrador y sin fecha de publicacion")
    void nuevoArticuloEsBorrador() {
        Article article = new Article("Titulo", "slug", "Resumen", "# Contenido", AHORA);

        assertThat(article.getStatus()).isEqualTo(ArticleStatus.BORRADOR);
        assertThat(article.getPublishedAt()).isNull();
        assertThat(article.getCreatedAt()).isEqualTo(AHORA);
    }

    @Test
    @DisplayName("Publicar fija la fecha y el estado")
    void publicarFijaEstadoYFecha() {
        Article article = new Article("Titulo", "slug", "Resumen", "# Contenido", AHORA);

        article.publish(AHORA.plusSeconds(60));

        assertThat(article.getStatus()).isEqualTo(ArticleStatus.PUBLICADO);
        assertThat(article.getPublishedAt()).isEqualTo(AHORA.plusSeconds(60));
    }

    @Test
    @DisplayName("Editar no cambia el estado ni la fecha de publicacion")
    void editarNoCambiaLaPublicacion() {
        Article article = new Article("Titulo", "slug", "Resumen", "# Contenido", AHORA);
        article.publish(AHORA.plusSeconds(60));

        article.edit("Otro titulo", "otro-slug", "Otro resumen", "# Otro contenido", AHORA.plusSeconds(120));

        assertThat(article.getTitle()).isEqualTo("Otro titulo");
        assertThat(article.getSlug()).isEqualTo("otro-slug");
        assertThat(article.getStatus()).isEqualTo(ArticleStatus.PUBLICADO);
        assertThat(article.getPublishedAt()).isEqualTo(AHORA.plusSeconds(60));
    }
}
