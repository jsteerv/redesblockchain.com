package com.redesblockchain.modules.media.infrastructure;

import com.redesblockchain.modules.media.domain.AlmacenArchivos;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;

/**
 * Guarda los archivos en un directorio del contenedor (un volumen de Docker en el VPS).
 * Las claves las genera el servidor, pero se comprueba que la ruta resuelta no se salga
 * del directorio: un nombre con `..` no puede leer fuera de el.
 */
@Component
public class AlmacenEnDisco implements AlmacenArchivos {

    private final Path base;

    public AlmacenEnDisco(@Value("${app.media-dir}") String directorio) {
        this.base = Path.of(directorio).toAbsolutePath().normalize();
    }

    @Override
    public void guardar(String clave, byte[] contenido) {
        Path destino = resolver(clave);
        try {
            Files.createDirectories(base);
            // CREATE_NEW: si la clave ya existiera, se falla en lugar de pisar un archivo.
            Files.write(destino, contenido, StandardOpenOption.CREATE_NEW);
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo guardar el archivo " + clave, ex);
        }
    }

    @Override
    public Optional<byte[]> leer(String clave) {
        Path origen = resolver(clave);
        if (!Files.isRegularFile(origen)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Files.readAllBytes(origen));
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo leer el archivo " + clave, ex);
        }
    }

    private Path resolver(String clave) {
        Path ruta = base.resolve(clave).normalize();
        if (!ruta.startsWith(base)) {
            throw new IllegalArgumentException("Clave de archivo no valida: " + clave);
        }
        return ruta;
    }
}
