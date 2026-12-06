package com.redesblockchain.modules.users.application;

import org.springframework.security.core.AuthenticationException;

/**
 * La IP ha superado el limite de intentos de inicio de sesion. Es una excepcion de
 * autenticacion para que el filtro de login la gestione como un fallo mas, pero la
 * respuesta es un 429 en lugar de una redireccion a la pagina de error.
 */
public class LimiteDeTasaExcedido extends AuthenticationException {

    private final long esperaSegundos;

    public LimiteDeTasaExcedido(long esperaSegundos) {
        super("Se ha superado el limite de intentos de inicio de sesion");
        this.esperaSegundos = esperaSegundos;
    }

    /** Segundos que faltan para que la IP pueda volver a intentarlo. */
    public long getEsperaSegundos() {
        return esperaSegundos;
    }
}
