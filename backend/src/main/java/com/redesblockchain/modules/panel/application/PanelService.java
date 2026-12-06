package com.redesblockchain.modules.panel.application;

import com.redesblockchain.modules.content.application.ArticleService;
import com.redesblockchain.modules.media.application.MediaService;
import com.redesblockchain.modules.outbox.application.OutboxService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reune los indicadores del dashboard a partir de los casos de uso de cada modulo. No
 * tiene dominio ni infraestructura propios: solo suma lo que ya existe.
 */
@Service
public class PanelService {

    private final ArticleService articulos;
    private final MediaService medios;
    private final OutboxService outbox;

    public PanelService(ArticleService articulos, MediaService medios, OutboxService outbox) {
        this.articulos = articulos;
        this.medios = medios;
        this.outbox = outbox;
    }

    @Transactional(readOnly = true)
    public ResumenPanel resumen() {
        return new ResumenPanel(articulos.contarPorEstado(), medios.listar(0, 1).totalElementos(),
                outbox.resumen(), articulos.ultimosPublicados());
    }
}
