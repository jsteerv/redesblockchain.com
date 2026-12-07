package com.redesblockchain.modules.engagement.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class TraficoTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)",
            "Mozilla/5.0 (compatible; bingbot/2.0)",
            "curl/8.5.0",
            "python-requests/2.31.0",
            "facebookexternalhit/1.1",
            "WhatsApp/2.23"})
    void shouldDetectarWhenElAgenteEsDeUnRastreador(String agente) {
        assertThat(Trafico.esRastreador(agente)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0 Safari/537.36",
            "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 Version/17.0 Mobile Safari/604.1",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:133.0) Gecko/20100101 Firefox/133.0"})
    void shouldNoDetectarWhenElAgenteEsDeUnNavegador(String agente) {
        assertThat(Trafico.esRastreador(agente)).isFalse();
    }

    @Test
    void shouldTratarComoRastreadorWhenNoHayAgente() {
        assertThat(Trafico.esRastreador(null)).isTrue();
    }
}
