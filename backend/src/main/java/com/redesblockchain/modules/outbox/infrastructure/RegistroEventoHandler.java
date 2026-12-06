package com.redesblockchain.modules.outbox.infrastructure;

import com.redesblockchain.modules.outbox.application.ManejadorEvento;
import com.redesblockchain.modules.outbox.domain.EventoDominio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Manejador por defecto: deja en el log la traza de cada evento entregado. Es el
 * consumidor mientras no haya ninguno de negocio; el payload no se escribe en el log
 * para no sacar datos del articulo fuera de la base de datos.
 */
@Component
public class RegistroEventoHandler implements ManejadorEvento {

    private static final Logger LOG = LoggerFactory.getLogger(RegistroEventoHandler.class);

    @Override
    public boolean admite(String tipo) {
        return true;
    }

    @Override
    public void manejar(EventoDominio evento) {
        LOG.info("Evento entregado: {} de {} {}", evento.tipo(), evento.tipoAgregado(), evento.idAgregado());
    }
}
