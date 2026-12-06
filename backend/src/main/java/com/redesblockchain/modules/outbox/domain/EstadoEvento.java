package com.redesblockchain.modules.outbox.domain;

/** Ciclo de vida de un evento en el outbox: esperando, entregado o descartado tras varios fallos. */
public enum EstadoEvento {
    PENDIENTE,
    PUBLICADO,
    FALLIDO
}
