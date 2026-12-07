package com.redesblockchain.modules.search.application;

import com.redesblockchain.modules.search.infrastructure.ArticleSearchDao;
import com.redesblockchain.shared.application.Pagina;
import com.redesblockchain.shared.web.LimitadorDeVentana;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.util.List;

@Service
public class SearchService {

    public static final int TAMANO_PAGINA = 10;
    /** Tope de caracteres de la consulta: acota el trabajo de PostgreSQL. */
    private static final int LONGITUD_MAXIMA = 200;
    /** Busquedas desde una misma IP dentro de la ventana. */
    public static final int MAX_BUSQUEDAS_POR_IP = 30;
    public static final Duration VENTANA_BUSQUEDA = Duration.ofMinutes(1);

    private final ArticleSearchDao dao;
    private final LimitadorDeVentana limitador;

    public SearchService(ArticleSearchDao dao, Clock clock) {
        this.dao = dao;
        this.limitador = new LimitadorDeVentana(MAX_BUSQUEDAS_POR_IP, VENTANA_BUSQUEDA, clock);
    }

    /**
     * Busca en los articulos publicados.
     *
     * @param ip direccion de quien busca: cada IP tiene su limite de busquedas
     * @throws LimiteDeBusquedaExcedido si la IP ha superado el limite
     */
    @Transactional(readOnly = true)
    public Pagina<SearchResult> buscar(String consulta, int pagina, String ip) {
        String texto = consulta == null ? "" : consulta.strip();
        if (texto.isEmpty()) {
            // Una consulta vacia no llega a PostgreSQL, asi que no gasta el limite.
            return new Pagina<>(List.of(), 0, TAMANO_PAGINA, 0, 0);
        }
        if (!limitador.permitido(ip)) {
            throw new LimiteDeBusquedaExcedido(limitador.esperaSegundos(ip));
        }
        limitador.registrar(ip);
        if (texto.length() > LONGITUD_MAXIMA) {
            texto = texto.substring(0, LONGITUD_MAXIMA);
        }
        int numero = Math.max(pagina, 0);
        long total = dao.contar(texto);
        List<SearchResult> resultados = dao.buscar(texto, TAMANO_PAGINA, numero * TAMANO_PAGINA);
        int totalPaginas = (int) Math.ceil((double) total / TAMANO_PAGINA);
        return new Pagina<>(resultados, numero, TAMANO_PAGINA, total, totalPaginas);
    }
}
