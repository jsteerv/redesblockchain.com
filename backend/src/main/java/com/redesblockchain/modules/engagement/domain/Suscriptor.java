package com.redesblockchain.modules.engagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Alta de newsletter. El correo es unico: volver a suscribirse con el mismo correo no
 * crea un segundo registro.
 */
@Entity
@Table(name = "subscriber")
public class Suscriptor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email", nullable = false, unique = true, length = Correo.LONGITUD_MAXIMA)
    private String correo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EstadoSuscriptor estado;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Suscriptor() {
        // Requerido por JPA.
    }

    public Suscriptor(Correo correo, Instant ahora) {
        this.correo = correo.valor();
        this.estado = EstadoSuscriptor.ACTIVO;
        this.createdAt = ahora;
    }

    public void darDeBaja() {
        this.estado = EstadoSuscriptor.BAJA;
    }

    public Long getId() {
        return id;
    }

    public String getCorreo() {
        return correo;
    }

    public EstadoSuscriptor getEstado() {
        return estado;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
