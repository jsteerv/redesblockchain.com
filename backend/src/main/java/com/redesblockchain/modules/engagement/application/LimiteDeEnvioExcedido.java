package com.redesblockchain.modules.engagement.application;

/** La IP ha superado el limite de envios de un formulario publico. La vista responde 429. */
public class LimiteDeEnvioExcedido extends RuntimeException {
    private final long esperaSegundos;

    public LimiteDeEnvioExcedido(long esperaSegundos) {
        super("Se ha superado el límite de envíos. Vuelve a intentarlo en " + esperaSegundos + " segundos.");
        this.esperaSegundos = esperaSegundos;
    }

    public long getEsperaSegundos() {
        return esperaSegundos;
    }
}
