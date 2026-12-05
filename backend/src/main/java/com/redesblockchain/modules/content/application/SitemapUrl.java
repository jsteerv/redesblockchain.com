package com.redesblockchain.modules.content.application;

/** Una URL del sitemap: ubicacion y, si se conoce, fecha de ultima modificacion (ISO). */
public record SitemapUrl(String loc, String lastmod) {
}
