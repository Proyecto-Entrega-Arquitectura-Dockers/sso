package edu.javeriana.sso.sso.subastas;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Subasta {
    public static final String ACTIVA = "ACTIVA";
    public static final String CERRANDO = "CERRANDO";   // la instancia que ganó el "claim" la está cerrando
    public static final String CERRADA = "CERRADA";
    public static final String DESIERTA = "DESIERTA";   // cerró sin ofertas
    public static final String CANCELADA = "CANCELADA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long bienId;
    private Instant fechaInicio;
    private Instant fechaCierre;
    private String estado = ACTIVA;
    private String ganadorCedula;
    private BigDecimal valorGanador;

    protected Subasta() {}

    public Subasta(Long bienId, Instant fechaInicio, Instant fechaCierre) {
        this.bienId = bienId; this.fechaInicio = fechaInicio; this.fechaCierre = fechaCierre;
    }

    public boolean aceptaOfertas(Instant ahora) {
        return ACTIVA.equals(estado) && !ahora.isBefore(fechaInicio) && ahora.isBefore(fechaCierre);
    }

    public Long getId() { return id; }
    public Long getBienId() { return bienId; }
    public Instant getFechaInicio() { return fechaInicio; }
    public Instant getFechaCierre() { return fechaCierre; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getGanadorCedula() { return ganadorCedula; }
    public void setGanadorCedula(String c) { this.ganadorCedula = c; }
    public BigDecimal getValorGanador() { return valorGanador; }
    public void setValorGanador(BigDecimal v) { this.valorGanador = v; }
}
