package com.redesblockchain.modules.panel.application;

import com.redesblockchain.modules.content.application.ArticleCard;
import com.redesblockchain.modules.content.application.ConteoArticulos;
import com.redesblockchain.modules.outbox.application.ResumenOutbox;

import java.util.List;

/** Indicadores del dashboard. Todos salen de la base de datos: no hay cifras estimadas. */
public record ResumenPanel(ConteoArticulos articulos, long medios, ResumenOutbox outbox,
                           List<ArticleCard> ultimosPublicados, long visitas30dias, long suscriptores,
                           long mensajesSinLeer) {
}
