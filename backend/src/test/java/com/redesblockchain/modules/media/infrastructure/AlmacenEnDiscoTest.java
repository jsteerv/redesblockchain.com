package com.redesblockchain.modules.media.infrastructure;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Almacen de medios en disco. Las claves las genera el servidor, pero el almacen no se
 * fia: comprueba que la ruta resuelta no se salga del directorio.
 */
class AlmacenEnDiscoTest {

    private static final byte[] CONTENIDO = "imagen".getBytes(StandardCharsets.UTF_8);

    @TempDir
    Path directorio;

    @Test
    void shouldGuardarYLeerWhenLaClaveEsValida() {
        AlmacenEnDisco almacen = new AlmacenEnDisco(directorio.toString());

        almacen.guardar("abc.png", CONTENIDO);

        assertThat(almacen.leer("abc.png")).contains(CONTENIDO);
    }

    @Test
    void shouldDevolverVacioWhenElArchivoNoExiste() {
        assertThat(new AlmacenEnDisco(directorio.toString()).leer("no-existe.png")).isEmpty();
    }

    @Test
    void shouldRechazarWhenLaClaveSeSaleDelDirectorio() {
        AlmacenEnDisco almacen = new AlmacenEnDisco(directorio.toString());

        assertThatThrownBy(() -> almacen.leer("../../etc/passwd"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> almacen.guardar("../fuera.png", CONTENIDO))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> almacen.leer("/etc/passwd"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldNoLeerFueraDelDirectorioWhenLaClaveEsAbsoluta() throws Exception {
        Path fuera = Files.createTempFile("rbc-fuera", ".txt");
        Files.writeString(fuera, "secreto");
        AlmacenEnDisco almacen = new AlmacenEnDisco(directorio.toString());

        assertThatThrownBy(() -> almacen.leer(fuera.toString())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldFallarWhenLaClaveYaExiste() {
        AlmacenEnDisco almacen = new AlmacenEnDisco(directorio.toString());
        almacen.guardar("abc.png", CONTENIDO);

        assertThatThrownBy(() -> almacen.guardar("abc.png", CONTENIDO))
                .isInstanceOf(java.io.UncheckedIOException.class);
    }
}
