package com.redesblockchain.modules.engagement.application;

import com.redesblockchain.modules.engagement.domain.Correo;
import com.redesblockchain.modules.engagement.domain.EstadoSuscriptor;
import com.redesblockchain.modules.engagement.domain.PoliticaDeEnvio;
import com.redesblockchain.modules.engagement.domain.Suscriptor;
import com.redesblockchain.modules.engagement.infrastructure.SuscriptorDao;
import com.redesblockchain.modules.engagement.infrastructure.SuscriptorRepository;
import com.redesblockchain.shared.application.Pagina;
import com.redesblockchain.shared.application.Paginacion;
import com.redesblockchain.shared.audit.AuditService;
import com.redesblockchain.shared.domain.RecursoNoEncontrado;
import com.redesblockchain.shared.web.LimitadorDeVentana;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Map;

/**
 * Casos de uso de la newsletter: el alta desde el formulario publico y la gestion desde
 * el panel. No se envia correo: el alta solo se guarda.
 */
@Service
public class NewsletterService {
    private static final String ENTIDAD = "subscriber";

    private final SuscriptorRepository repository;
    private final SuscriptorDao altas;
    private final AuditService auditoria;
    private final Clock clock;
    private final LimitadorDeVentana limitador;

    public NewsletterService(SuscriptorRepository repository, SuscriptorDao altas, AuditService auditoria,
                             Clock clock) {
        this.repository = repository;
        this.altas = altas;
        this.auditoria = auditoria;
        this.clock = clock;
        this.limitador = new LimitadorDeVentana(PoliticaDeEnvio.MAX_ALTAS_POR_IP,
                PoliticaDeEnvio.VENTANA_FORMULARIOS, PoliticaDeEnvio.MAXIMO_CLAVES, clock);
    }

    /**
     * Da de alta un correo. Es idempotente: un correo ya suscrito no crea un segundo
     * registro ni cambia su estado.
     *
     * @return false si el envio es automatizado (campo trampa relleno) y no se ha guardado
     * @throws LimiteDeEnvioExcedido si la IP ha superado el limite de altas
     */
    @Transactional
    public boolean suscribir(NewsletterRequest datos, String ip) {
        if (PoliticaDeEnvio.esEnvioAutomatizado(datos.sitioWeb())) {
            return false;
        }
        if (!limitador.permitido(ip)) {
            throw new LimiteDeEnvioExcedido(limitador.esperaSegundos(ip));
        }
        limitador.registrar(ip);
        altas.insertarSiNoExiste(Correo.de(datos.correo()).valor(), clock.instant());
        return true;
    }

    // ---------- Panel ----------

    @Transactional(readOnly = true)
    public Pagina<SuscriptorDto> listar(int pagina, int tamano) {
        return Pagina.de(repository.findAllByOrderByCreatedAtDesc(Paginacion.de(pagina, tamano)),
                NewsletterService::ficha);
    }

    @Transactional
    public SuscriptorDto darDeBaja(Long id, Long actorId) {
        Suscriptor suscriptor = repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontrado(ENTIDAD, String.valueOf(id)));
        String antes = suscriptor.getEstado().name();
        suscriptor.darDeBaja();
        // Sin el correo en el rastro: es un dato personal y la auditoria no se puede borrar.
        auditoria.registrar(actorId, "SUBSCRIBER_UNSUBSCRIBED", ENTIDAD, id,
                Map.of("estado", antes), Map.of("estado", suscriptor.getEstado().name()));
        return ficha(suscriptor);
    }

    @Transactional(readOnly = true)
    public long contarActivos() {
        return repository.countByEstado(EstadoSuscriptor.ACTIVO);
    }

    private static SuscriptorDto ficha(Suscriptor suscriptor) {
        return new SuscriptorDto(suscriptor.getId(), suscriptor.getCorreo(), suscriptor.getEstado().name(),
                suscriptor.getCreatedAt());
    }
}
