package com.redesblockchain.modules.outbox.application;

/** Numero de eventos del outbox en cada estado. */
public record ResumenOutbox(long pendientes, long publicados, long fallidos) {
}
