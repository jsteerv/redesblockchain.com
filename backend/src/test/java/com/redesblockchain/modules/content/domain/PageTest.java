package com.redesblockchain.modules.content.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class PageTest {

    private static final Instant AHORA = Instant.parse("2026-12-05T10:00:00Z");

    @Test
    void shouldEmpezarComoBorradorWhenSeCreaUnaPagina() {
        Page pagina = new Page("Acerca de", "acerca-de", "Texto", AHORA);

        assertThat(pagina.getStatus()).isEqualTo(PageStatus.BORRADOR);
        assertThat(pagina.getPublishedAt()).isNull();
        assertThat(pagina.getUpdatedAt()).isEqualTo(AHORA);
    }

    @Test
    void shouldFijarEstadoYFechaWhenSePublica() {
        Page pagina = new Page("Acerca de", "acerca-de", "Texto", AHORA);

        pagina.publish(AHORA.plusSeconds(60));

        assertThat(pagina.getStatus()).isEqualTo(PageStatus.PUBLICADO);
        assertThat(pagina.getPublishedAt()).isEqualTo(AHORA.plusSeconds(60));
    }

    @Test
    void shouldActualizarLaFechaDeCambioWhenSeEdita() {
        Page pagina = new Page("Acerca de", "acerca-de", "Texto", AHORA);

        pagina.edit("Sobre mí", "sobre-mi", "Otro texto", AHORA.plusSeconds(120));

        assertThat(pagina.getTitle()).isEqualTo("Sobre mí");
        assertThat(pagina.getSlug()).isEqualTo("sobre-mi");
        assertThat(pagina.getContentMd()).isEqualTo("Otro texto");
        assertThat(pagina.getUpdatedAt()).isEqualTo(AHORA.plusSeconds(120));
        assertThat(pagina.getStatus()).isEqualTo(PageStatus.BORRADOR);
    }
}
