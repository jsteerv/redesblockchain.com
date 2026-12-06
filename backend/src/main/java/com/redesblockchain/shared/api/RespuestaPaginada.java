package com.redesblockchain.shared.api;

import com.redesblockchain.shared.application.Pagina;

import java.util.List;

/**
 * Pagina de resultados de la API. Los numeros de pagina empiezan en cero.
 * Es el unico formato de paginacion que ve el cliente: no se serializa {@code Page}
 * de Spring Data, que expone la implementacion.
 */
public record RespuestaPaginada<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> RespuestaPaginada<T> de(Pagina<T> pagina) {
        return new RespuestaPaginada<>(pagina.contenido(), pagina.numero(), pagina.tamano(),
                pagina.totalElementos(), pagina.totalPaginas());
    }
}
