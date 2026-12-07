package com.redesblockchain.shared.web;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Limite de tasa en memoria: una ventana deslizante de eventos por clave, que suele ser
 * una IP. Cada instancia guarda su propio limite y su propia ventana.
 *
 * <p>Es en memoria y no en la base de datos a proposito: hay un solo contenedor, y asi
 * una rafaga de peticiones no escribe una fila por cada una. Si el mapa de claves llega
 * al tope, se vacia: es un limite de seguridad, no de exactitud.
 */
public class LimitadorDeVentana {
    /** Tope de claves recordadas por defecto. Si se supera, se vacia la memoria. */
    public static final int MAXIMO_CLAVES_POR_DEFECTO = 10_000;

    private final int maximo;
    private final Duration ventana;
    private final int maximoClaves;
    private final Clock clock;
    private final Map<String, Deque<Instant>> eventosPorClave = new ConcurrentHashMap<>();

    public LimitadorDeVentana(int maximo, Duration ventana, Clock clock) {
        this(maximo, ventana, MAXIMO_CLAVES_POR_DEFECTO, clock);
    }

    public LimitadorDeVentana(int maximo, Duration ventana, int maximoClaves, Clock clock) {
        this.maximo = maximo;
        this.ventana = ventana;
        this.maximoClaves = maximoClaves;
        this.clock = clock;
    }

    /** Indica si la clave puede hacer un intento mas. No cuenta el intento: solo consulta. */
    public boolean permitido(String clave) {
        Deque<Instant> eventos = eventosPorClave.get(clave);
        if (eventos == null) {
            return true;
        }
        purgar(eventos);
        if (eventos.isEmpty()) {
            eventosPorClave.remove(clave);
            return true;
        }
        return eventos.size() < maximo;
    }

    public void registrar(String clave) {
        if (eventosPorClave.size() >= maximoClaves) {
            eventosPorClave.clear();
        }
        Deque<Instant> eventos = eventosPorClave.computeIfAbsent(clave, nueva -> new ConcurrentLinkedDeque<>());
        purgar(eventos);
        eventos.addLast(clock.instant());
    }

    /** Segundos que faltan para que el evento mas antiguo salga de la ventana. */
    public long esperaSegundos(String clave) {
        Deque<Instant> eventos = eventosPorClave.get(clave);
        Instant primero = eventos == null ? null : eventos.peekFirst();
        if (primero == null) {
            return 0;
        }
        Duration restante = Duration.between(clock.instant(), primero.plus(ventana));
        return Math.max(1, restante.toSeconds());
    }

    private void purgar(Deque<Instant> eventos) {
        Instant limite = clock.instant().minus(ventana);
        while (!eventos.isEmpty() && !eventos.peekFirst().isAfter(limite)) {
            eventos.pollFirst();
        }
    }
}
