package com.redesblockchain.modules.users.infrastructure;

import com.redesblockchain.modules.users.domain.PoliticaDeAcceso;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Limite de tasa del login por IP: una ventana deslizante con los ultimos fallos.
 *
 * <p>Es en memoria y no en la base de datos a proposito: hay un solo contenedor, y asi
 * un intento de fuerza bruta no escribe una fila por cada peticion.
 */
@Component
public class LimitadorDeTasa {

    /** Tope de IPs recordadas. Si se supera, se vacia la memoria: es un limite de seguridad, no de exactitud. */
    private static final int MAXIMO_IPS = 10_000;

    private final Clock clock;
    private final Map<String, Deque<Instant>> fallosPorIp = new ConcurrentHashMap<>();

    public LimitadorDeTasa(Clock clock) {
        this.clock = clock;
    }

    /** Indica si la IP puede intentarlo. No cuenta el intento: solo consulta. */
    public boolean permitido(String ip) {
        Deque<Instant> fallos = fallosPorIp.get(ip);
        if (fallos == null) {
            return true;
        }
        purgar(fallos);
        if (fallos.isEmpty()) {
            fallosPorIp.remove(ip);
            return true;
        }
        return fallos.size() < PoliticaDeAcceso.MAX_FALLOS_POR_IP;
    }

    public void registrarFallo(String ip) {
        if (fallosPorIp.size() >= MAXIMO_IPS) {
            fallosPorIp.clear();
        }
        Deque<Instant> fallos = fallosPorIp.computeIfAbsent(ip, clave -> new ConcurrentLinkedDeque<>());
        purgar(fallos);
        fallos.addLast(clock.instant());
    }

    /** Segundos que faltan para que el fallo mas antiguo salga de la ventana. */
    public long esperaSegundos(String ip) {
        Deque<Instant> fallos = fallosPorIp.get(ip);
        Instant primero = fallos == null ? null : fallos.peekFirst();
        if (primero == null) {
            return 0;
        }
        Duration restante = Duration.between(clock.instant(), primero.plus(PoliticaDeAcceso.VENTANA_LIMITE_TASA));
        return Math.max(1, restante.toSeconds());
    }

    private void purgar(Deque<Instant> fallos) {
        Instant limite = clock.instant().minus(PoliticaDeAcceso.VENTANA_LIMITE_TASA);
        while (!fallos.isEmpty() && !fallos.peekFirst().isAfter(limite)) {
            fallos.pollFirst();
        }
    }
}
