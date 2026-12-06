package com.redesblockchain.shared.application;

import org.springframework.data.domain.PageRequest;

/**
 * Peticion de pagina para los repositorios, con el tope de elementos por pagina.
 * El tope evita que una peticion pida la tabla entera. El orden lo fija cada consulta.
 */
public final class Paginacion {

    public static final int TAMANO_MAXIMO = 100;

    private Paginacion() {
    }

    public static PageRequest de(int pagina, int tamano) {
        return PageRequest.of(Math.max(pagina, 0), Math.min(Math.max(tamano, 1), TAMANO_MAXIMO));
    }
}
