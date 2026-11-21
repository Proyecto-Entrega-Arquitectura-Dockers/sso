package edu.javeriana.sso.sso.common;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;

/** Mensajes de las colas (ver CONTRATOS.md). */
public final class Mensajes {
    private Mensajes() {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SubastaPublicada(Long subastaId, Long bienId, String bienNombre, String categoria) {}

    /** Un aviso por cliente suscrito a la categoría de una subasta nueva. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AvisoSuscriptor(String cedula, Long subastaId, String bienNombre, String categoria) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OfertaSuperada(String cedulaSuperado, Long subastaId, String bienNombre, BigDecimal nuevoValor) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SubastaCerrada(Long subastaId, Long bienId, String bienNombre, String ganadorCedula, BigDecimal valor) {}

    /** canal: SMS | CORREO */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Notificacion(String cedula, String canal, String asunto, String mensaje) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ItemCompra(String idBien, int cantidad) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CompraPagada(String numeroCompra, String cedula, List<ItemCompra> items,
                               BigDecimal valorPagado, String direccionEnvio) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RespuestaIntegracion(String numeroCompra, String sistema, String estado, String detalle) {}
}
