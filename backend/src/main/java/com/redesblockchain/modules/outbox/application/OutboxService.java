package com.redesblockchain.modules.outbox.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.redesblockchain.modules.outbox.domain.EstadoEvento;
import com.redesblockchain.modules.outbox.domain.EventoDominio;
import com.redesblockchain.modules.outbox.domain.OutboxEvent;
import com.redesblockchain.modules.outbox.domain.OutboxRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Map;

/** Escritura y consulta de los eventos de dominio del outbox. */
@Service
public class OutboxService {

    /** Intentos de entrega antes de descartar un evento. */
    public static final int MAX_INTENTOS = 3;

    private static final TypeReference<Map<String, Object>> JSON = new TypeReference<>() {
    };

    private final OutboxRepository repository;
    private final ObjectMapper mapper;
    private final Clock clock;

    public OutboxService(OutboxRepository repository, ObjectMapper mapper, Clock clock) {
        this.repository = repository;
        this.mapper = mapper;
        this.clock = clock;
    }

    /**
     * Registra un evento en la misma transaccion que el cambio que lo origina: si el
     * cambio se revierte, el evento tambien. Por eso exige que ya haya una transaccion.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(EventoDominio evento) {
        repository.guardar(OutboxEvent.pendiente(evento, aJson(evento.datos()), clock.instant()));
    }

    /**
     * Suma un intento fallido en una transaccion propia: la entrega fallida ya se ha
     * revertido y no debe arrastrar el recuento del fallo.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarFallo(Long id, String error) {
        repository.buscarPorId(id).ifPresent(evento -> evento.registrarFallo(error, MAX_INTENTOS));
    }

    /** Cuantos eventos hay en cada estado: lo pide el dashboard. */
    @Transactional(readOnly = true)
    public ResumenOutbox resumen() {
        return new ResumenOutbox(repository.contarPorEstado(EstadoEvento.PENDIENTE),
                repository.contarPorEstado(EstadoEvento.PUBLICADO),
                repository.contarPorEstado(EstadoEvento.FALLIDO));
    }

    @Transactional(readOnly = true)
    public List<EventoDto> ultimos(int limite) {
        return repository.ultimos(limite).stream().map(OutboxService::dto).toList();
    }

    private Map<String, Object> aJson(Object datos) {
        return datos == null ? Map.of() : mapper.convertValue(datos, JSON);
    }

    private static EventoDto dto(OutboxEvent evento) {
        return new EventoDto(evento.getId(), evento.getAggregateType(), evento.getAggregateId(), evento.getType(),
                evento.getPayload(), evento.getStatus().name(), evento.getAttempts(), evento.getCreatedAt(),
                evento.getPublishedAt(), evento.getLastError());
    }
}
