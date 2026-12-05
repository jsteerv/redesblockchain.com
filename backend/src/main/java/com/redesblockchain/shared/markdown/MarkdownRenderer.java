package com.redesblockchain.shared.markdown;

import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.DefaultUrlSanitizer;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Convierte el Markdown del contenido en HTML para las vistas.
 *
 * <p>El HTML crudo del Markdown se escapa y los enlaces se restringen a los esquemas
 * http, https y mailto (mas los relativos): el resultado se inserta en la vista sin
 * escapado adicional, asi que tiene que ser seguro por construccion.
 */
@Component
public class MarkdownRenderer {

    private static final Parser PARSER = Parser.builder().build();
    private static final HtmlRenderer RENDERER = HtmlRenderer.builder()
            .escapeHtml(true)
            .sanitizeUrls(true)
            .urlSanitizer(new DefaultUrlSanitizer(List.of("http", "https", "mailto")))
            .build();

    public String aHtml(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            return "";
        }
        Node documento = PARSER.parse(markdown);
        return RENDERER.render(documento);
    }
}
