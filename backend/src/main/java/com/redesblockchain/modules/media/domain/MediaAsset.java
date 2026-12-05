package com.redesblockchain.modules.media.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Set;

/**
 * Archivo de imagen subido al sitio. La subida desde la interfaz llega en S3;
 * aqui quedan las reglas que debe cumplir cualquier archivo que se registre.
 */
@Entity
@Table(name = "media_asset")
public class MediaAsset {

    /** Tipos admitidos: JPG, PNG y WebP. */
    public static final Set<String> TIPOS_PERMITIDOS = Set.of("image/jpeg", "image/png", "image/webp");
    public static final long TAMANO_MAXIMO_BYTES = 5L * 1024 * 1024;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String filename;

    @Column(name = "content_type", nullable = false, length = 120)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    private Integer width;

    private Integer height;

    /** Nombre con el que se guarda el archivo en el almacenamiento: lo genera el servidor. */
    @Column(name = "storage_key", nullable = false, unique = true, length = 255)
    private String storageKey;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected MediaAsset() {
        // Requerido por JPA.
    }

    public MediaAsset(String filename, String contentType, long sizeBytes,
                      Integer width, Integer height, String storageKey, Instant now) {
        validar(contentType, sizeBytes);
        this.filename = filename;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.width = width;
        this.height = height;
        this.storageKey = storageKey;
        this.createdAt = now;
    }

    /** Reglas de validacion de una subida: tipo en la lista permitida y tamano dentro del limite. */
    public static void validar(String contentType, long sizeBytes) {
        if (!TIPOS_PERMITIDOS.contains(contentType)) {
            throw new IllegalArgumentException("Tipo de archivo no permitido: " + contentType);
        }
        if (sizeBytes <= 0 || sizeBytes > TAMANO_MAXIMO_BYTES) {
            throw new IllegalArgumentException(
                    "Tamano fuera de rango (maximo " + TAMANO_MAXIMO_BYTES + " bytes): " + sizeBytes);
        }
    }

    public Long getId() {
        return id;
    }

    public String getFilename() {
        return filename;
    }

    public String getContentType() {
        return contentType;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public Integer getWidth() {
        return width;
    }

    public Integer getHeight() {
        return height;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
