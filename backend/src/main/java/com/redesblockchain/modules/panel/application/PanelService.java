package com.redesblockchain.modules.panel.application;

import com.redesblockchain.modules.content.application.ArticleService;
import com.redesblockchain.modules.engagement.application.ContactoService;
import com.redesblockchain.modules.engagement.application.NewsletterService;
import com.redesblockchain.modules.engagement.application.VisitasService;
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

    private static final int DIAS_VISITAS = 30;

    private final ArticleService articulos;
    private final MediaService medios;
    private final OutboxService outbox;
    private final VisitasService visitas;
    private final NewsletterService newsletter;
    private final ContactoService contactos;

    public PanelService(ArticleService articulos, MediaService medios, OutboxService outbox,
                        VisitasService visitas, NewsletterService newsletter, ContactoService contactos) {
        this.articulos = articulos;
        this.medios = medios;
        this.outbox = outbox;
        this.visitas = visitas;
        this.newsletter = newsletter;
        this.contactos = contactos;
    }

    @Transactional(readOnly = true)
    public ResumenPanel resumen() {
        return new ResumenPanel(articulos.contarPorEstado(), medios.listar(0, 1).totalElementos(),
                outbox.resumen(), articulos.ultimosPublicados(), visitas.resumen(DIAS_VISITAS).total(),
                newsletter.contarActivos(), contactos.contarSinLeer());
    }
}
