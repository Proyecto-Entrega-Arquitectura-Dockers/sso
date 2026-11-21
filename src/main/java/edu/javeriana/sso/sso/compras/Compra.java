package edu.javeriana.sso.sso.compras;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.Instant;

/** Un proceso de compra por bien ganado (no por cliente). numeroCompra = "C-" + id de la subasta. */
@Entity
public class Compra {
    public static final String PENDIENTE_INICIO = "PENDIENTE_INICIO";       // ganó; falta que el cliente la inicie
    public static final String VALIDANDO_OFAC = "VALIDANDO_OFAC";           // OFAC ENPROCESO o sin respuesta: reintenta el timer
    public static final String OFAC_APROBADA = "OFAC_APROBADA";             // falta crear la solicitud de pago en YoPago
    public static final String OFAC_RECHAZADA = "OFAC_RECHAZADA";
    public static final String ESPERANDO_PAGO = "ESPERANDO_PAGO";
    public static final String ENVIANDO_A_SISTEMAS = "ENVIANDO_A_SISTEMAS"; // pagada; falta confirmación de SIN y SEN
    public static final String TERMINADA = "TERMINADA";
    public static final String ERROR_INTEGRACION = "ERROR_INTEGRACION";

    @Id
    private String numeroCompra;
    private Long subastaId;
    private Long bienId;
    private String bienNombre;
    private String cedula;
    private BigDecimal valorOferta;
    private BigDecimal valorTotal;          // oferta + impuestos
    private String estado;
    private String idValidacionOfac;
    private String urlPago;
    private BigDecimal valorPagado;
    private boolean sinConfirmado;
    private boolean senConfirmado;
    private String detalle;
    private Instant leaseHasta;             // quién tiene la compra en este momento (timers)
    private Instant creadaEn;
    private Instant actualizadaEn;

    protected Compra() {}

    public Compra(String numeroCompra, Long subastaId, Long bienId, String bienNombre, String cedula,
                  BigDecimal valorOferta, BigDecimal valorTotal) {
        this.numeroCompra = numeroCompra; this.subastaId = subastaId; this.bienId = bienId; this.bienNombre = bienNombre;
        this.cedula = cedula; this.valorOferta = valorOferta; this.valorTotal = valorTotal;
        this.estado = PENDIENTE_INICIO;
        this.creadaEn = Instant.now();
        this.actualizadaEn = this.creadaEn;
    }

    public String getNumeroCompra() { return numeroCompra; }
    public Long getSubastaId() { return subastaId; }
    public Long getBienId() { return bienId; }
    public String getBienNombre() { return bienNombre; }
    public String getCedula() { return cedula; }
    public BigDecimal getValorOferta() { return valorOferta; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public String getEstado() { return estado; }
    public String getIdValidacionOfac() { return idValidacionOfac; }
    public String getUrlPago() { return urlPago; }
    public BigDecimal getValorPagado() { return valorPagado; }
    public boolean isSinConfirmado() { return sinConfirmado; }
    public boolean isSenConfirmado() { return senConfirmado; }
    public String getDetalle() { return detalle; }
    public Instant getCreadaEn() { return creadaEn; }
    public Instant getActualizadaEn() { return actualizadaEn; }
}
