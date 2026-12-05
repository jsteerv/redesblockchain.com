package com.redesblockchain.modules.content.api;

import com.redesblockchain.modules.content.application.SitemapService;
import com.redesblockchain.modules.content.application.SitemapUrl;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * sitemap.xml y robots.txt se generan en el servidor: dependen del contenido
 * publicado y de la URL base configurada (APP_BASE_URL).
 */
@Controller
public class SeoController {

    private final SitemapService sitemap;

    public SeoController(SitemapService sitemap) {
        this.sitemap = sitemap;
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    @ResponseBody
    public String sitemap() {
        List<SitemapUrl> urls = sitemap.urls();
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        for (SitemapUrl url : urls) {
            xml.append("  <url><loc>").append(escapar(url.loc())).append("</loc>");
            if (url.lastmod() != null) {
                xml.append("<lastmod>").append(url.lastmod()).append("</lastmod>");
            }
            xml.append("</url>\n");
        }
        xml.append("</urlset>\n");
        return xml.toString();
    }

    @GetMapping(value = "/robots.txt", produces = "text/plain;charset=UTF-8")
    @ResponseBody
    public String robots() {
        return "User-agent: *\n"
                + "Allow: /\n"
                + "Disallow: /admin\n"
                + "Disallow: /api/\n"
                + "Sitemap: " + sitemap.baseUrl() + "/sitemap.xml\n";
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
