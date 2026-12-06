package com.redesblockchain.modules.media.application;

import com.redesblockchain.modules.media.domain.MediaAsset;
import com.redesblockchain.modules.media.infrastructure.MediaAssetRepository;
import com.redesblockchain.shared.application.Pagina;
import com.redesblockchain.shared.application.Paginacion;
import com.redesblockchain.shared.domain.RecursoNoEncontrado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consulta de los medios registrados. La subida llega con la SPA del panel (S3):
 * aqui solo se listan los metadatos de los archivos que ya existen.
 */
@Service
public class MediaService {

    private static final String ENTIDAD = "media_asset";

    private final MediaAssetRepository repository;

    public MediaService(MediaAssetRepository repository) {
        this.repository = repository;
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

    private static MedioDto ficha(MediaAsset medio) {
        return new MedioDto(medio.getId(), medio.getFilename(), medio.getContentType(), medio.getSizeBytes(),
                medio.getWidth(), medio.getHeight(), medio.getStorageKey(), medio.getCreatedAt());
    }
}
