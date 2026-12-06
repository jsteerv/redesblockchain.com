package com.redesblockchain.modules.media.application;

/** Contenido de un medio listo para servirse: sus bytes y el tipo con el que se guardaron. */
public record ArchivoServido(String contentType, byte[] contenido) {
}
