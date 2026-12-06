package com.redesblockchain.modules.outbox.application;

import com.redesblockchain.modules.outbox.domain.EventoDominio;

/**
 * Consumidor de eventos de dominio. Cada modulo que quiera reaccionar a algo registra un
 * bean que implemente esta interfaz; el dispatcher se lo entrega si admite su tipo.
 *
 * <p>La entrega es «al menos una vez»: un manejador que tenga efectos externos tiene que
 * poder repetirse sin duplicarlos.
 */
public interface ManejadorEvento {

    boolean admite(String tipo);

    void manejar(EventoDominio evento);
}
