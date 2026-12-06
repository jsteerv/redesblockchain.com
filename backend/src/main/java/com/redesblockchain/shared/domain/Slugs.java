package com.redesblockchain.shared.domain;

/**
 * Formato de los slugs del sitio: kebab-case (minusculas, numeros y guiones).
 * Es una constante para que la validacion de la API y la unicidad de la base de datos
 * hablen del mismo formato.
 */
public final class Slugs {

    public static final String FORMATO = "^[a-z0-9]+(?:-[a-z0-9]+)*$";

    private Slugs() {
    }
}
