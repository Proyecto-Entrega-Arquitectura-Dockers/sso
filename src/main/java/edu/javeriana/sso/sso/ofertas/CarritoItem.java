package edu.javeriana.sso.sso.ofertas;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

/** Subasta que el cliente seleccionó con el valor que piensa ofertar (aún no es una oferta). */
@Entity
public class CarritoItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String cedula;
    private Long subastaId;
    private BigDecimal valor;

    protected CarritoItem() {}

    public CarritoItem(String cedula, Long subastaId, BigDecimal valor) {
        this.cedula = cedula; this.subastaId = subastaId; this.valor = valor;
    }

    public Long getId() { return id; }
    public String getCedula() { return cedula; }
    public Long getSubastaId() { return subastaId; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
}
