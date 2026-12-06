package com.redesblockchain.shared.domain;

/**
 * El estado actual del recurso impide la operacion: slug repetido, version desactualizada...
 * La API lo traduce a un 409 (RFC 7807) con el codigo interno que lleva la excepcion.
 */
public class Conflicto extends RuntimeException {

    private final String codigo;

    public Conflicto(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
