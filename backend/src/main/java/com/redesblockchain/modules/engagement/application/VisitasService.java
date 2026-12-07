package com.redesblockchain.modules.engagement.application;

import com.redesblockchain.modules.engagement.domain.PoliticaDeEnvio;
import com.redesblockchain.modules.engagement.domain.Trafico;
import com.redesblockchain.modules.engagement.infrastructure.PageViewDao;
import com.redesblockchain.shared.web.LimitadorDeVentana;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Contador de visitas por articulo y dia. No guarda IP, cookie ni ningun dato personal:
 * solo el numero de visitas de cada articulo en cada dia (en UTC).
 */
@Service
public class VisitasService {
    /** Tope del periodo que se puede consultar. */
    public static final int DIAS_MAXIMOS = 365;
    private static final int ARTICULOS_MAS_LEIDOS = 10;
    private static final Logger LOG = LoggerFactory.getLogger(VisitasService.class);

    private final PageViewDao dao;
    private final Clock clock;
    private final LimitadorDeVentana limitador;

    public VisitasService(PageViewDao dao, Clock clock) {
        this.dao = dao;
        this.clock = clock;
        this.limitador = new LimitadorDeVentana(PoliticaDeEnvio.MAX_VISITAS_POR_ARTICULO,
                PoliticaDeEnvio.VENTANA_VISITAS, PoliticaDeEnvio.MAXIMO_CLAVES, clock);
    }

    /**
     * Suma una visita al articulo. No cuenta la de quien tiene sesion abierta en el panel,
     * la de un rastreador ni la de una IP que ya ha superado el limite. Si la base de datos
     * falla, la visita se pierde: contar no puede tumbar la pagina del articulo.
     */
    public void registrar(Long articuloId, String ip, String agente, boolean conSesion) {
        if (conSesion || Trafico.esRastreador(agente)) {
            return;
        }
        String clave = ip + "|" + articuloId;
        if (!limitador.permitido(clave)) {
            return;
        }
        limitador.registrar(clave);
        try {
            dao.registrar(articuloId, LocalDate.now(clock));
        } catch (DataAccessException ex) {
            LOG.warn("No se pudo registrar la visita al articulo {}", articuloId);
        }
    }

    /** Visitas de los ultimos {@code dias} dias, incluido hoy. */
    @Transactional(readOnly = true)
    public ResumenVisitas resumen(int dias) {
        int periodo = Math.min(Math.max(dias, 1), DIAS_MAXIMOS);
        LocalDate desde = LocalDate.now(clock).minusDays(periodo - 1L);
        return new ResumenVisitas(periodo, dao.totalDesde(desde), dao.porDiaDesde(desde),
                dao.porArticuloDesde(desde, ARTICULOS_MAS_LEIDOS));
    }
}
