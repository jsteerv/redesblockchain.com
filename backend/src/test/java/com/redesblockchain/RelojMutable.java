package com.redesblockchain;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** Reloj de prueba que se puede avanzar sin esperas. */
public final class RelojMutable extends Clock {

    private final ZoneId zona;
    private Instant instante;

    public RelojMutable(Instant instante) {
        this(instante, ZoneOffset.UTC);
    }

    private RelojMutable(Instant instante, ZoneId zona) {
        this.instante = instante;
        this.zona = zona;
    }

    public void avanzar(Duration duracion) {
        instante = instante.plus(duracion);
    }

    @Override
    public ZoneId getZone() {
        return zona;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return new RelojMutable(instante, zone);
    }

    @Override
    public Instant instant() {
        return instante;
    }
}
