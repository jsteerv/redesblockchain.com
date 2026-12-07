package com.redesblockchain.modules.engagement.domain;

import java.util.regex.Pattern;

/**
 * Deteccion de rastreadores por el agente de usuario. Es una heuristica: no distingue
 * todos los robots, pero evita que los mas comunes inflen el contador de visitas.
 */
public final class Trafico {
    private static final Pattern RASTREADORES = Pattern.compile(
            "bot|crawler|spider|slurp|bingpreview|facebookexternalhit|whatsapp|telegram|"
                    + "curl|wget|python-requests|java/|go-http|libwww|scrapy",
            Pattern.CASE_INSENSITIVE);

    private Trafico() {
    }

    /** Sin agente de usuario se trata como rastreador: los navegadores siempre lo envian. */
    public static boolean esRastreador(String agente) {
        return agente == null || RASTREADORES.matcher(agente).find();
    }
}
