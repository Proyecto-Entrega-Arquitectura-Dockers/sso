package edu.javeriana.sso.sso.ofertas;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Interés del cliente en una categoría de bienes: se le avisa cuando se publica una subasta de esa categoría. */
@Entity
public class Suscripcion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String cedula;
    private String categoria;

    protected Suscripcion() {}

    public Suscripcion(String cedula, String categoria) {
        this.cedula = cedula; this.categoria = categoria;
    }

    public Long getId() { return id; }
    public String getCedula() { return cedula; }
    public String getCategoria() { return categoria; }
}
