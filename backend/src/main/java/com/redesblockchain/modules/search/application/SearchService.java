package com.redesblockchain.modules.search.application;

import com.redesblockchain.modules.search.infrastructure.ArticleSearchDao;
import com.redesblockchain.shared.application.Pagina;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SearchService {

    public static final int TAMANO_PAGINA = 10;
    /** Tope de caracteres de la consulta: acota el trabajo de PostgreSQL. */
    private static final int LONGITUD_MAXIMA = 200;

    private final ArticleSearchDao dao;

    public SearchService(ArticleSearchDao dao) {
        this.dao = dao;
    }

    @Transactional(readOnly = true)
    public Pagina<SearchResult> buscar(String consulta, int pagina) {
        String texto = consulta == null ? "" : consulta.strip();
        if (texto.isEmpty()) {
            return new Pagina<>(List.of(), 0, TAMANO_PAGINA, 0, 0);
        }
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
