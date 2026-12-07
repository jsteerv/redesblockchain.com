package com.redesblockchain;

import com.redesblockchain.modules.engagement.application.ContactoDto;
import com.redesblockchain.modules.engagement.application.ContactoRequest;
import com.redesblockchain.modules.engagement.application.ContactoService;
import com.redesblockchain.modules.engagement.application.NewsletterRequest;
import com.redesblockchain.modules.engagement.application.NewsletterService;
import com.redesblockchain.shared.audit.AuditService;
import com.redesblockchain.shared.audit.RegistroAuditoria;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Moderacion de los mensajes de contacto y gestion de las altas de newsletter desde el panel. */
class EngagementApiTest extends ApiTest {

    private static final String IP = "203.0.113.20";

    @Autowired
    private ContactoService contactos;

    @Autowired
    private NewsletterService newsletter;

    @Autowired
    private AuditService auditoria;

    @Test
    void shouldListarLosMensajesSinArchivarWhenSePideLaBandeja() throws Exception {
        Long id = crearMensaje("ana@ejemplo.com");

        mockMvc.perform(get("/api/v1/contactos").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].id").value(id))
            .andExpect(jsonPath("$.content[0].nombre").value("Ana"))
            .andExpect(jsonPath("$.content[0].correo").value("ana@ejemplo.com"))
            .andExpect(jsonPath("$.content[0].leido").value(false))
            .andExpect(jsonPath("$.content[0].archivado").value(false));

        mockMvc.perform(post("/api/v1/contactos/" + id + "/archivar").with(comoAdmin()).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.archivado").value(true));

        mockMvc.perform(get("/api/v1/contactos").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(get("/api/v1/contactos").param("bandeja", "false").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void shouldMarcarComoLeidoYAuditarSoloElEstadoWhenLoPideElAdmin() throws Exception {
        Long id = crearMensaje("ana@ejemplo.com");

        mockMvc.perform(post("/api/v1/contactos/" + id + "/leer").with(comoAdmin()).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.leido").value(true))
            .andExpect(jsonPath("$.archivado").value(false));

        assertThat(rastrosDe("CONTACT_READ")).singleElement().satisfies(rastro -> {
            assertThat(rastro.action()).isEqualTo("CONTACT_READ");
            assertThat(rastro.entityType()).isEqualTo("contact_message");
            assertThat(rastro.entityId()).isEqualTo(id);
            assertThat(rastro.actorId()).isEqualTo(admin().getId());
            assertThat(rastro.before()).isEqualTo(Map.of("leido", false));
            assertThat(rastro.after()).isEqualTo(Map.of("leido", true));
            // El mensaje lleva datos personales: no se copian al registro de auditoria.
            assertThat(rastro.after().toString()).doesNotContain("ana@ejemplo.com");
        });
    }

    @Test
    void shouldDevolver404WhenElMensajeNoExiste() throws Exception {
        mockMvc.perform(post("/api/v1/contactos/999999/leer").with(comoAdmin()).with(csrf()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void shouldListarLasAltasWhenSePidenLosSuscriptores() throws Exception {
        newsletter.suscribir(new NewsletterRequest("Ana@Ejemplo.com", null), IP);

        mockMvc.perform(get("/api/v1/suscriptores").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].correo").value("ana@ejemplo.com"))
            .andExpect(jsonPath("$.content[0].estado").value("ACTIVO"));
    }

    @Test
    void shouldDarDeBajaYAuditarSoloElEstadoWhenLoPideElAdmin() throws Exception {
        newsletter.suscribir(new NewsletterRequest("ana@ejemplo.com", null), IP);
        Long id = newsletter.listar(0, 1).contenido().get(0).id();

        mockMvc.perform(post("/api/v1/suscriptores/" + id + "/baja").with(comoAdmin()).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estado").value("BAJA"));

        assertThat(newsletter.contarActivos()).isZero();
        assertThat(rastrosDe("SUBSCRIBER_UNSUBSCRIBED")).singleElement().satisfies(rastro -> {
            assertThat(rastro.action()).isEqualTo("SUBSCRIBER_UNSUBSCRIBED");
            assertThat(rastro.before()).isEqualTo(Map.of("estado", "ACTIVO"));
            assertThat(rastro.after()).isEqualTo(Map.of("estado", "BAJA"));
            assertThat(rastro.after().toString()).doesNotContain("ana@ejemplo.com");
        });
    }

    @Test
    void shouldSumarLosIndicadoresWhenSePideElResumenDelPanel() throws Exception {
        contactos.enviar(new ContactoRequest("Ana", "ana@ejemplo.com", null, "Quiero escribirte.", null), IP);
        newsletter.suscribir(new NewsletterRequest("ana@ejemplo.com", null), IP);

        mockMvc.perform(get("/api/v1/panel/resumen").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.visitas30dias").value(0))
            .andExpect(jsonPath("$.suscriptores").value(1))
            .andExpect(jsonPath("$.mensajesSinLeer").value(1));
    }

    /** El arranque deja el rastro de creacion del ADMIN: se filtra por la accion que se prueba. */
    private List<RegistroAuditoria> rastrosDe(String accion) {
        return auditoria.listar(0, 50).contenido().stream()
                .filter(rastro -> rastro.action().equals(accion))
                .toList();
    }

    private Long crearMensaje(String correo) {
        contactos.enviar(new ContactoRequest("Ana", correo, "Hola", "Quiero escribirte.", null), IP);
        ContactoDto creado = contactos.listar(0, 1, false).contenido().get(0);
        return creado.id();
    }
}
