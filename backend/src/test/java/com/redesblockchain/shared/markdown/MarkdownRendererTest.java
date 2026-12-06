package com.redesblockchain.shared.markdown;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MarkdownRendererTest {

    private final MarkdownRenderer renderer = new MarkdownRenderer();

    @Test
    void shouldConvertirTitulosYListasWhenElMarkdownEsValido() {
        String html = renderer.aHtml("# Título\n\n- Uno\n- Dos\n");

        assertThat(html).contains("<h2>Título</h2>", "<li>Uno</li>", "<li>Dos</li>");
    }

    @Test
    void shouldBajarUnNivelLosEncabezadosWhenSeRenderiza() {
        String html = renderer.aHtml("# Uno\n## Dos\n##### Cinco\n###### Seis\n");

        assertThat(html).contains("<h2>Uno</h2>", "<h3>Dos</h3>", "<h6>Cinco</h6>", "<h6>Seis</h6>");
        assertThat(html).doesNotContain("<h1>");
    }

    @Test
    void shouldEscaparElHtmlCrudoWhenElContenidoLoIncluye() {
        String html = renderer.aHtml("Hola <script>alert('x')</script> mundo");

        assertThat(html).doesNotContain("<script>");
        assertThat(html).contains("&lt;script&gt;");
    }

    @Test
    void shouldDescartarLosEnlacesPeligrososWhenElEsquemaNoEsSeguro() {
        String html = renderer.aHtml("[clic](javascript:alerta) [datos](data:text/html,hola) ![imagen](javascript:alerta)");

        assertThat(html).doesNotContain("javascript:", "data:");
        assertThat(html).contains("clic", "datos", "imagen");
    }

    @Test
    void shouldConservarLosEnlacesWhenSonRelativosOConEsquemaSeguro() {
        String html = renderer.aHtml("[a](/ruta) [b](https://ejemplo.test/x) [c](mailto:hola@ejemplo.test)");

        assertThat(html).contains("href=\"/ruta\"", "href=\"https://ejemplo.test/x\"",
                "href=\"mailto:hola@ejemplo.test\"");
    }

    @Test
    void shouldDevolverUnaCadenaVaciaWhenElMarkdownEsNuloOVacio() {
        assertThat(renderer.aHtml(null)).isEmpty();
        assertThat(renderer.aHtml("   ")).isEmpty();
    }
}
