package com.redesblockchain.modules.engagement.domain;

import java.time.Duration;

/**
 * Limites de los formularios publicos y del registro de visitas. Son constantes del
 * dominio: no dependen del servidor ni de la configuracion, y los tests las usan tal cual.
 */
public final class PoliticaDeEnvio {
    /** Mensajes de contacto desde una misma IP dentro de la ventana. */
    public static final int MAX_MENSAJES_POR_IP = 3;
    /** Altas de newsletter desde una misma IP dentro de la ventana. */
    public static final int MAX_ALTAS_POR_IP = 5;
    public static final Duration VENTANA_FORMULARIOS = Duration.ofMinutes(10);
    /** Visitas a un mismo articulo desde una misma IP dentro de la ventana. */
    public static final int MAX_VISITAS_POR_ARTICULO = 20;
    public static final Duration VENTANA_VISITAS = Duration.ofMinutes(1);
    /** Tope de claves recordadas por cada limitador. Si se supera, se vacia la memoria. */
    public static final int MAXIMO_CLAVES = 10_000;

    private PoliticaDeEnvio() {
    }

    /** Un campo trampa relleno delata un envio automatizado: una persona no lo ve. */
    public static boolean esEnvioAutomatizado(String campoTrampa) {
        return campoTrampa != null && !campoTrampa.isBlank();
    }
}
