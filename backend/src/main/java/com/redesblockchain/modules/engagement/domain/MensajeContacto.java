package com.redesblockchain.modules.engagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Mensaje enviado desde el formulario de contacto. Se guarda tal cual llega y se modera
 * desde el panel: marcarlo como leido y archivarlo. No se borra.
 */
@Entity
@Table(name = "contact_message")
public class MensajeContacto {
    public static final int LONGITUD_MAXIMA_NOMBRE = 160;
    public static final int LONGITUD_MAXIMA_ASUNTO = 200;
    public static final int LONGITUD_MAXIMA_CUERPO = 4000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = LONGITUD_MAXIMA_NOMBRE)
    private String nombre;

    @Column(name = "email", nullable = false, length = Correo.LONGITUD_MAXIMA)
    private String correo;

    @Column(name = "subject", length = LONGITUD_MAXIMA_ASUNTO)
    private String asunto;

    @Column(name = "body", nullable = false, columnDefinition = "text")
    private String cuerpo;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "read_at")
    private Instant readAt;

    @Column(name = "archived_at")
    private Instant archivedAt;

    protected MensajeContacto() {
        // Requerido por JPA.
    }

    public MensajeContacto(String nombre, Correo correo, String asunto, String cuerpo, Instant ahora) {
        this.nombre = obligatorio(nombre, "El nombre");
        this.correo = correo.valor();
        this.asunto = asunto == null || asunto.isBlank() ? null : asunto.strip();
        this.cuerpo = obligatorio(cuerpo, "El mensaje");
        this.createdAt = ahora;
    }

    public void marcarLeido(Instant ahora) {
        if (readAt == null) {
            readAt = ahora;
        }
    }

    public void archivar(Instant ahora) {
        if (archivedAt == null) {
            archivedAt = ahora;
        }
    }

    public boolean leido() {
        return readAt != null;
    }

    public boolean archivado() {
        return archivedAt != null;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getAsunto() {
        return asunto;
    }

    public String getCuerpo() {
        return cuerpo;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    private static String obligatorio(String texto, String etiqueta) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(etiqueta + " no puede estar vacío");
        }
        return texto.strip();
    }
}
