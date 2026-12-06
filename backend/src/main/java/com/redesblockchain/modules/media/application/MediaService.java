package com.redesblockchain.modules.media.application;

import com.redesblockchain.modules.media.domain.AlmacenArchivos;
import com.redesblockchain.modules.media.domain.FormatoImagen;
import com.redesblockchain.modules.media.domain.MediaAsset;
import com.redesblockchain.modules.media.infrastructure.MediaAssetRepository;
import com.redesblockchain.shared.application.Pagina;
import com.redesblockchain.shared.application.Paginacion;
import com.redesblockchain.shared.audit.AuditService;
import com.redesblockchain.shared.domain.RecursoNoEncontrado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Clock;
import java.util.Optional;
import java.util.UUID;

/**
 * Consulta y subida de los medios. El archivo se escribe en el almacenamiento antes de
 * confirmar su registro: si la transaccion falla, queda un archivo sin registrar que
 * nunca se sirve, y nunca al reves.
 */
@Service
public class MediaService {

    private static final String ENTIDAD = "media_asset";
    private static final String PREFIJO_URL = "/img/";
    private static final int LONGITUD_MAXIMA_NOMBRE = 255;

    private final MediaAssetRepository repository;
    private final AlmacenArchivos almacen;
    private final AuditService auditoria;
    private final Clock clock;

    public MediaService(MediaAssetRepository repository, AlmacenArchivos almacen, AuditService auditoria,
                        Clock clock) {
        this.repository = repository;
        this.almacen = almacen;
        this.auditoria = auditoria;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Pagina<MedioDto> listar(int pagina, int tamano) {
        return Pagina.de(repository.findAllByOrderByCreatedAtDesc(Paginacion.de(pagina, tamano)),
                MediaService::ficha);
    }

    @Transactional(readOnly = true)
    public MedioDto obtener(Long id) {
        return repository.findById(id).map(MediaService::ficha)
                .orElseThrow(() -> new RecursoNoEncontrado(ENTIDAD, String.valueOf(id)));
    }

    @Transactional
    public MedioDto subir(MultipartFile archivo, Long actorId) {
        if (archivo.getSize() > MediaAsset.TAMANO_MAXIMO_BYTES) {
            throw new MaxUploadSizeExceededException(MediaAsset.TAMANO_MAXIMO_BYTES);
        }
        byte[] contenido = leer(archivo);
        FormatoImagen formato = FormatoImagen.detectar(contenido)
                .orElseThrow(() -> new IllegalArgumentException("El archivo no es una imagen PNG, JPEG o WebP"));
        String clave = UUID.randomUUID() + "." + formato.extension();
        almacen.guardar(clave, contenido);
        MediaAsset medio = new MediaAsset(nombreOriginal(archivo.getOriginalFilename()), formato.contentType(),
                contenido.length, null, null, clave, clock.instant());
        repository.save(medio);
        MedioDto creado = ficha(medio);
        auditoria.registrar(actorId, "MEDIA_UPLOADED", ENTIDAD, medio.getId(), null, creado);
        return creado;
    }

    /** Contenido de un medio registrado; vacio si no existe o su archivo ya no esta. */
    @Transactional(readOnly = true)
    public Optional<ArchivoServido> cargar(String clave) {
        return repository.findByStorageKey(clave)
                .flatMap(medio -> almacen.leer(clave).map(contenido ->
                        new ArchivoServido(medio.getContentType(), contenido)));
    }

    private static byte[] leer(MultipartFile archivo) {
        if (archivo.isEmpty()) {
            throw new IllegalArgumentException("El archivo esta vacio");
        }
        try {
            return archivo.getBytes();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo leer el archivo recibido", ex);
        }
    }

    /** Se queda con el nombre del archivo sin carpetas y lo recorta al largo de la columna. */
    private static String nombreOriginal(String nombre) {
        if (nombre == null) {
            return "imagen";
        }
        String limpio = nombre.replaceAll("^.*[/\\\\]", "");
        if (limpio.isBlank()) {
            return "imagen";
        }
        return limpio.length() > LONGITUD_MAXIMA_NOMBRE ? limpio.substring(0, LONGITUD_MAXIMA_NOMBRE) : limpio;
    }

    private static MedioDto ficha(MediaAsset medio) {
        return new MedioDto(medio.getId(), medio.getFilename(), medio.getContentType(), medio.getSizeBytes(),
                medio.getWidth(), medio.getHeight(), medio.getStorageKey(), PREFIJO_URL + medio.getStorageKey(),
                medio.getCreatedAt());
    }
}
