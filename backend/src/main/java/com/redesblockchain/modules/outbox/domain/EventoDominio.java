package com.redesblockchain.modules.outbox.domain;

/**
 * Lo que un modulo comunica al resto: que ha pasado algo en un agregado suyo.
 *
 * <p>{@code datos} es un DTO del modulo que lo emite (nunca una entidad); el outbox lo
 * guarda como JSON. El tipo sigue la convencion {@code agregado.hecho} en minusculas,
 * por ejemplo {@code articulo.publicado}.
 */
public record EventoDominio(String tipoAgregado, Long idAgregado, String tipo, Object datos) {

    public EventoDominio {
        if (tipoAgregado == null || tipoAgregado.isBlank()) {
            throw new IllegalArgumentException("El evento necesita el tipo de agregado");
        }
        if (idAgregado == null) {
            throw new IllegalArgumentException("El evento necesita el identificador del agregado");
        }
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("El evento necesita un tipo");
        }
    }
}
