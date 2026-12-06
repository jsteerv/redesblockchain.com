package com.redesblockchain.modules.users.domain;

import java.time.Duration;

/**
 * Reglas del inicio de sesion. Son constantes del dominio: no dependen del servidor
 * ni de la configuracion, y los tests las usan tal cual.
 */
public final class PoliticaDeAcceso {

    /** Fallos seguidos de una cuenta antes de bloquearla. */
    public static final int MAX_INTENTOS_FALLIDOS = 5;

    /** Tiempo que dura el bloqueo de una cuenta. */
    public static final Duration DURACION_BLOQUEO = Duration.ofMinutes(15);

    /** Fallos desde una misma IP dentro de la ventana antes de rechazarla sin comprobar nada. */
    public static final int MAX_FALLOS_POR_IP = 10;

    public static final Duration VENTANA_LIMITE_TASA = Duration.ofMinutes(1);

    /** Longitud minima de una contrasena nueva. */
    public static final int LONGITUD_MINIMA_PASSWORD = 12;

    private PoliticaDeAcceso() {
    }
}
