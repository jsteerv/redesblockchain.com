package com.redesblockchain.modules.media.api;

import com.redesblockchain.modules.media.application.ArchivoServido;
import com.redesblockchain.modules.media.application.MediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Optional;

/**
 * Sirve las imagenes de los articulos. Es publico porque el sitio las muestra sin
 * sesion; solo se sirve lo que esta registrado, y el nombre solo puede ser una clave
 * generada por el servidor.
 */
@RestController
@Validated
@Tag(name = "Medios")
public class MediosPublicosController {

    private static final String CLAVE = "[0-9a-f-]{36}\\.(png|jpg|webp)";

    private final MediaService medios;

    public MediosPublicosController(MediaService medios) {
        this.medios = medios;
    }

    @GetMapping("/img/{archivo}")
    @Operation(summary = "Servir una imagen subida al sitio")
    public ResponseEntity<byte[]> servir(@PathVariable("archivo") @Pattern(regexp = CLAVE) String archivo) {
        Optional<ArchivoServido> servido = medios.cargar(archivo);
        if (servido.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        ArchivoServido medio = servido.get();
        // El nombre es unico y no cambia: se puede guardar en cache para siempre.
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(medio.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
                .body(medio.contenido());
    }
}
