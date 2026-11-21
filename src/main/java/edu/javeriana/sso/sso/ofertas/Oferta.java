package edu.javeriana.sso.sso.ofertas;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Oferta {
    public static final String LIDER = "LIDER";           // la mayor oferta vigente
    public static final String SUPERADA = "SUPERADA";
    public static final String GANADORA = "GANADORA";
    public static final String PERDEDORA = "PERDEDORA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long subastaId;
    private Long bienId;
    private String cedula;
    private BigDecimal valor;
    private String estado;
    private Instant fecha;

    protected Oferta() {}

    public Oferta(Long subastaId, Long bienId, String cedula, BigDecimal valor, String estado, Instant fecha) {
        this.subastaId = subastaId; this.bienId = bienId; this.cedula = cedula;
        this.valor = valor; this.estado = estado; this.fecha = fecha;
    }

    public Long getId() { return id; }
    public Long getSubastaId() { return subastaId; }
    public Long getBienId() { return bienId; }
    public String getCedula() { return cedula; }
    public BigDecimal getValor() { return valor; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Instant getFecha() { return fecha; }
}
