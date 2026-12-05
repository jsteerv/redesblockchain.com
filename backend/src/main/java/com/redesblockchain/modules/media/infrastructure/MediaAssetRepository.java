package com.redesblockchain.modules.media.infrastructure;

import com.redesblockchain.modules.media.domain.MediaAsset;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaAssetRepository extends JpaRepository<MediaAsset, Long> {
}
