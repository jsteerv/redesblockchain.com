package com.redesblockchain.modules.media.domain;

import java.util.Optional;

/**
 * Formatos de imagen admitidos. El formato se deduce de los primeros bytes del archivo
 * y no de lo que declara el cliente: un `Content-Type` se puede poner a mano, la
 * cabecera del archivo no.
 */
public enum FormatoImagen {

    PNG("image/png", "png", new int[]{0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A}),
    JPEG("image/jpeg", "jpg", new int[]{0xFF, 0xD8, 0xFF}),
    WEBP("image/webp", "webp", new int[]{0x52, 0x49, 0x46, 0x46});

    /** Posicion en la que WEBP lleva su firma, despues del tamaño del contenedor RIFF. */
    private static final int DESPLAZAMIENTO_WEBP = 8;
    private static final int[] FIRMA_WEBP = {0x57, 0x45, 0x42, 0x50};

    private final String contentType;
    private final String extension;
    private final int[] firma;

    FormatoImagen(String contentType, String extension, int[] firma) {
        this.contentType = contentType;
        this.extension = extension;
        this.firma = firma;
    }

    public String contentType() {
        return contentType;
    }

    public String extension() {
        return extension;
    }

    public static Optional<FormatoImagen> detectar(byte[] contenido) {
        if (contenido == null) {
            return Optional.empty();
        }
        for (FormatoImagen formato : values()) {
            if (formato.coincide(contenido)) {
                return Optional.of(formato);
            }
        }
        return Optional.empty();
    }

    private boolean coincide(byte[] contenido) {
        if (!empiezaPor(contenido, 0, firma)) {
            return false;
        }
        return this != WEBP || empiezaPor(contenido, DESPLAZAMIENTO_WEBP, FIRMA_WEBP);
    }

    private static boolean empiezaPor(byte[] contenido, int desplazamiento, int[] esperado) {
        if (contenido.length < desplazamiento + esperado.length) {
            return false;
        }
        for (int i = 0; i < esperado.length; i++) {
            if (Byte.toUnsignedInt(contenido[desplazamiento + i]) != esperado[i]) {
                return false;
            }
        }
        return true;
    }
}
