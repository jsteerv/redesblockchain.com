package com.redesblockchain.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AppConfig {

    /** El reloj se inyecta: los tests pueden fijar la hora sin esperar. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
