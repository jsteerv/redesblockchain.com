package com.redesblockchain.modules.media.application;

import java.time.Instant;

/** Metadatos de un archivo subido al sitio. */
public record MedioDto(Long id, String filename, String contentType, long sizeBytes, Integer width,
                       Integer height, String storageKey, String url, Instant createdAt) {
}
