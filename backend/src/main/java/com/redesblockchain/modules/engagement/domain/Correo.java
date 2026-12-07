package com.redesblockchain.modules.engagement.domain;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Correo electronico normalizado: sin espacios y en minusculas. Es un objeto valor, de
 * modo que dos direcciones que solo se diferencian en la caja son la misma.
 */
public final class Correo {
    public static final int LONGITUD_MAXIMA = 200;
    /** Formato minimo de una direccion: algo antes de la arroba y un dominio con punto. */
    public static final String FORMATO = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$";
    private static final Pattern PATRON = Pattern.compile(FORMATO);

    private final String valor;

    private Correo(String valor) {
        this.valor = valor;
    }

    public static Correo de(String texto) {
        String normalizado = texto == null ? "" : texto.strip().toLowerCase(Locale.ROOT);
        if (normalizado.length() > LONGITUD_MAXIMA || !PATRON.matcher(normalizado).matches()) {
            throw new IllegalArgumentException("El correo no tiene un formato válido");
        }
        return new Correo(normalizado);
    }

    public String valor() {
        return valor;
    }

    @Override
    public boolean equals(Object otro) {
        return this == otro || (otro instanceof Correo correo && valor.equals(correo.valor));
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor);
    }

    @Override
    public String toString() {
        return valor;
    }
}
