package com.redesblockchain.modules.search.application;

/** La IP ha superado el limite de busquedas. La ruta publica responde 429. */
public class LimiteDeBusquedaExcedido extends RuntimeException {
    private final long esperaSegundos;

    public LimiteDeBusquedaExcedido(long esperaSegundos) {
        super("Se ha superado el límite de búsquedas. Vuelve a intentarlo en " + esperaSegundos + " segundos.");
        this.esperaSegundos = esperaSegundos;
    }

    public long getEsperaSegundos() {
        return esperaSegundos;
    }
}
