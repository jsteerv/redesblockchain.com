package com.redesblockchain.shared.domain;

/**
 * El recurso pedido no existe o no esta publicado. La API lo traduce a un 404
 * (RFC 7807) y las vistas publicas muestran su propia pagina de error.
 */
public class RecursoNoEncontrado extends RuntimeException {

    private final String recurso;
    private final String identificador;

    public RecursoNoEncontrado(String recurso, String identificador) {
        super("No existe " + recurso + " con identificador '" + identificador + "'");
        this.recurso = recurso;
        this.identificador = identificador;
    }

    public String getRecurso() {
        return recurso;
    }

    public String getIdentificador() {
        return identificador;
    }
}
