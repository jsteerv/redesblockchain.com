package com.redesblockchain.modules.engagement.application;

import com.redesblockchain.modules.engagement.domain.Correo;
import com.redesblockchain.modules.engagement.domain.MensajeContacto;
import com.redesblockchain.modules.engagement.domain.PoliticaDeEnvio;
import com.redesblockchain.modules.engagement.infrastructure.MensajeContactoRepository;
import com.redesblockchain.shared.application.Pagina;
import com.redesblockchain.shared.application.Paginacion;
import com.redesblockchain.shared.audit.AuditService;
import com.redesblockchain.shared.domain.RecursoNoEncontrado;
import com.redesblockchain.shared.web.LimitadorDeVentana;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Map;

/** Casos de uso del contacto: el formulario publico y la moderacion desde el panel. */
@Service
public class ContactoService {
    private static final String ENTIDAD = "contact_message";

    private final MensajeContactoRepository repository;
    private final AuditService auditoria;
    private final Clock clock;
    private final LimitadorDeVentana limitador;

    public ContactoService(MensajeContactoRepository repository, AuditService auditoria, Clock clock) {
        this.repository = repository;
        this.auditoria = auditoria;
        this.clock = clock;
        this.limitador = new LimitadorDeVentana(PoliticaDeEnvio.MAX_MENSAJES_POR_IP,
                PoliticaDeEnvio.VENTANA_FORMULARIOS, PoliticaDeEnvio.MAXIMO_CLAVES, clock);
    }

    /**
     * Guarda un mensaje del formulario publico.
     *
     * @return false si el envio es automatizado (campo trampa relleno) y no se ha guardado
     * @throws LimiteDeEnvioExcedido si la IP ha superado el limite de envios
     */
    @Transactional
    public boolean enviar(ContactoRequest datos, String ip) {
        if (PoliticaDeEnvio.esEnvioAutomatizado(datos.sitioWeb())) {
            return false;
        }
        if (!limitador.permitido(ip)) {
            throw new LimiteDeEnvioExcedido(limitador.esperaSegundos(ip));
        }
        limitador.registrar(ip);
        repository.save(new MensajeContacto(datos.nombre(), Correo.de(datos.correo()), datos.asunto(),
                datos.cuerpo(), clock.instant()));
        return true;
    }

    // ---------- Panel ----------

    /**
     * @param soloBandeja true para ver solo los mensajes sin archivar
     */
    @Transactional(readOnly = true)
    public Pagina<ContactoDto> listar(int pagina, int tamano, boolean soloBandeja) {
        Pageable paginacion = Paginacion.de(pagina, tamano);
        Page<MensajeContacto> mensajes = soloBandeja
                ? repository.findByArchivedAtIsNullOrderByCreatedAtDesc(paginacion)
                : repository.findAllByOrderByCreatedAtDesc(paginacion);
        return Pagina.de(mensajes, ContactoService::ficha);
    }

    @Transactional
    public ContactoDto marcarLeido(Long id, Long actorId) {
        return moderar(id, actorId, "CONTACT_READ", true);
    }

    @Transactional
    public ContactoDto archivar(Long id, Long actorId) {
        return moderar(id, actorId, "CONTACT_ARCHIVED", false);
    }

    /** Mensajes sin leer que siguen en la bandeja. */
    @Transactional(readOnly = true)
    public long contarSinLeer() {
        return repository.countByReadAtIsNullAndArchivedAtIsNull();
    }

    private ContactoDto moderar(Long id, Long actorId, String accion, boolean leer) {
        MensajeContacto mensaje = repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontrado(ENTIDAD, String.valueOf(id)));
        String campo = leer ? "leido" : "archivado";
        boolean antes = leer ? mensaje.leido() : mensaje.archivado();
        if (leer) {
            mensaje.marcarLeido(clock.instant());
        } else {
            mensaje.archivar(clock.instant());
        }
        boolean despues = leer ? mensaje.leido() : mensaje.archivado();
        // La auditoria registra el cambio de estado y no el contenido: el mensaje lleva
        // datos personales y el registro de auditoria no se puede borrar.
        auditoria.registrar(actorId, accion, ENTIDAD, id, Map.of(campo, antes), Map.of(campo, despues));
        return ficha(mensaje);
    }

    private static ContactoDto ficha(MensajeContacto mensaje) {
        return new ContactoDto(mensaje.getId(), mensaje.getNombre(), mensaje.getCorreo(), mensaje.getAsunto(),
                mensaje.getCuerpo(), mensaje.leido(), mensaje.archivado(), mensaje.getCreatedAt());
    }
}
