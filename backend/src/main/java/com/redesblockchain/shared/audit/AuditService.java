package com.redesblockchain.shared.audit;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.redesblockchain.shared.application.Pagina;
import com.redesblockchain.shared.application.Paginacion;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Map;

/**
 * Registro de las acciones del panel. Es transversal: lo usan todos los modulos que
 * modifican algo, y por eso vive en lo compartido y no dentro de uno de ellos.
 */
@Service
public class AuditService {

    private static final TypeReference<Map<String, Object>> JSON = new TypeReference<>() {
    };

    private final AuditRepository repository;
    private final ObjectMapper mapper;
    private final Clock clock;

    public AuditService(AuditRepository repository, ObjectMapper mapper, Clock clock) {
        this.repository = repository;
        this.mapper = mapper;
        this.clock = clock;
    }

    /**
     * Anade un rastro en la misma transaccion que la accion que lo origina: si la accion
     * se revierte, el rastro tambien. Por eso exige que ya haya una transaccion abierta.
     *
     * @param antes   estado del recurso antes del cambio (null si se crea)
     * @param despues estado del recurso despues del cambio (null si se elimina)
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(Long actorId, String accion, String tipoEntidad, Long entidadId,
                          Object antes, Object despues) {
        repository.save(new AuditEntry(actorId, accion, tipoEntidad, entidadId,
                aJson(antes), aJson(despues), clock.instant()));
    }

    @Transactional(readOnly = true)
    public Pagina<RegistroAuditoria> listar(int pagina, int tamano) {
        return Pagina.de(repository.findAllByOrderByCreatedAtDesc(Paginacion.de(pagina, tamano)),
                AuditService::vista);
    }

    private Map<String, Object> aJson(Object objeto) {
        return objeto == null ? null : mapper.convertValue(objeto, JSON);
    }

    private static RegistroAuditoria vista(AuditEntry entrada) {
        return new RegistroAuditoria(entrada.getId(), entrada.getActorId(), entrada.getAction(),
                entrada.getEntityType(), entrada.getEntityId(), entrada.getBeforeJson(),
                entrada.getAfterJson(), entrada.getCreatedAt());
    }
}
