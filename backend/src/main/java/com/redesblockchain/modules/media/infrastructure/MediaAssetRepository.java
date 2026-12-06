package com.redesblockchain.modules.media.infrastructure;

import com.redesblockchain.modules.media.domain.MediaAsset;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MediaAssetRepository extends JpaRepository<MediaAsset, Long> {

    /** Listado del panel: el archivo subido mas recientemente primero. */
    Page<MediaAsset> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Optional<MediaAsset> findByStorageKey(String storageKey);
}
