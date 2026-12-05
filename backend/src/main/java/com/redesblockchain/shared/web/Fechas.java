package com.redesblockchain.shared.web;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formatea fechas en espanol para las vistas. Se hace aqui y no en la plantilla
 * para que el resultado no dependa de la configuracion regional del servidor.
 */
public final class Fechas {

    private static final Locale ESPANOL = Locale.of("es");
    private static final String PATRON = "d 'de' MMMM 'de' yyyy";
    private static final DateTimeFormatter INSTANTE =
            DateTimeFormatter.ofPattern(PATRON, ESPANOL).withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern(PATRON, ESPANOL);

    private Fechas() {
    }

    public static String enEspanol(Instant instante) {
        return INSTANTE.format(instante);
    }

    public static String enEspanol(LocalDate fecha) {
        return FECHA.format(fecha);
    }
}
