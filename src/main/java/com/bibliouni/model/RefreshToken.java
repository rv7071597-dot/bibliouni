package com.bibliouni.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Refresh token persistido: permite obtener un nuevo access token sin volver a iniciar sesión.
 * Se rota en cada uso (el anterior queda revocado) y se revoca al cerrar sesión.
 *
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String token;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "fecha_expiracion", nullable = false)
    private Instant fechaExpiracion;

    @Column(nullable = false)
    private boolean revocado = false;

    protected RefreshToken() {
    }

    public RefreshToken(String token, Usuario usuario, Instant fechaExpiracion) {
        this.token = token;
        this.usuario = usuario;
        this.fechaExpiracion = fechaExpiracion;
    }

    public boolean estaVigente(Instant ahora) {
        return !revocado && fechaExpiracion.isAfter(ahora);
    }

    public void revocar() {
        this.revocado = true;
    }

    public Long getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Instant getFechaExpiracion() {
        return fechaExpiracion;
    }

    public boolean isRevocado() {
        return revocado;
    }
}
