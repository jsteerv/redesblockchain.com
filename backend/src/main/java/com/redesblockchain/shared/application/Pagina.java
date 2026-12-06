package com.redesblockchain.shared.application;

import org.springframework.data.domain.Page;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Una pagina de resultados con lo necesario para pintar la paginacion.
 * Sustituye a {@code org.springframework.data.domain.Page} en las vistas:
 * las vistas no conocen Spring Data.
 */
public record Pagina<T>(List<T> contenido, int numero, int tamano, long totalElementos, int totalPaginas) {

    /** Convierte una pagina de entidades en una pagina de DTO con el mapper dado. */
    public static <E, T> Pagina<T> de(Page<E> pagina, Function<E, T> mapper) {
        return new Pagina<>(pagina.getContent().stream().map(mapper).toList(),
                pagina.getNumber(), pagina.getSize(), pagina.getTotalElements(), pagina.getTotalPages());
    }

    /** Ventana de numeros de pagina alrededor de la actual (base 0). */
    private static final int RADIO = 2;

    public boolean tieneAnterior() {
        return numero > 0;
    }

    public boolean tieneSiguiente() {
        return numero + 1 < totalPaginas;
    }

    public int anterior() {
        return numero - 1;
    }

    public int siguiente() {
        return numero + 1;
    }

    /** Numeros de pagina (base 0) que se muestran: como mucho {@code 2 * RADIO + 1}. */
    public List<Integer> numeros() {
        int desde = Math.max(0, numero - RADIO);
        int hasta = Math.min(totalPaginas - 1, numero + RADIO);
        List<Integer> ventana = new ArrayList<>(hasta - desde + 1);
        for (int n = desde; n <= hasta; n++) {
            ventana.add(n);
        }
        return ventana;
    }
}
