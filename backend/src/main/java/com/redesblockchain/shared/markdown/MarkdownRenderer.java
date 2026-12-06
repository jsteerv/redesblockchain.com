package com.redesblockchain.shared.markdown;

import org.commonmark.node.Heading;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.NodeRenderer;
import org.commonmark.renderer.html.HtmlNodeRendererContext;
import org.commonmark.renderer.html.DefaultUrlSanitizer;
import org.commonmark.renderer.html.HtmlRenderer;
import org.commonmark.renderer.html.HtmlWriter;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * Convierte el Markdown del contenido en HTML para las vistas.
 *
 * <p>El HTML crudo del Markdown se escapa y los enlaces se restringen a los esquemas
 * http, https y mailto (mas los relativos): el resultado se inserta en la vista sin
 * escapado adicional, asi que tiene que ser seguro por construccion.
 *
 * <p>Los encabezados del contenido bajan un nivel: el titulo de la pagina ya es el
 * unico h1 de la vista y el cuerpo en Markdown no debe repetirlo.
 */
@Component
public class MarkdownRenderer {

    private static final int NIVEL_MAXIMO = 6;

    private static final Parser PARSER = Parser.builder().build();
    private static final HtmlRenderer RENDERER = HtmlRenderer.builder()
            .escapeHtml(true)
            .sanitizeUrls(true)
            .urlSanitizer(new DefaultUrlSanitizer(List.of("http", "https", "mailto")))
            .nodeRendererFactory(MarkdownRenderer::encabezadosDesplazados)
            .build();

    public String aHtml(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            return "";
        }
        Node documento = PARSER.parse(markdown);
        return RENDERER.render(documento);
    }

    /** Sustituye el renderizador de encabezados: escribe h(nivel + 1), con tope en h6. */
    private static NodeRenderer encabezadosDesplazados(HtmlNodeRendererContext context) {
        return new NodeRenderer() {

            @Override
            public Set<Class<? extends Node>> getNodeTypes() {
                return Set.of(Heading.class);
            }

            @Override
            public void render(Node node) {
                Heading encabezado = (Heading) node;
                String etiqueta = "h" + Math.min(encabezado.getLevel() + 1, NIVEL_MAXIMO);
                HtmlWriter writer = context.getWriter();
                writer.line();
                writer.tag(etiqueta);
                Node hijo = encabezado.getFirstChild();
                while (hijo != null) {
                    context.render(hijo);
                    hijo = hijo.getNext();
                }
                writer.tag("/" + etiqueta);
                writer.line();
            }
        };
    }
}
