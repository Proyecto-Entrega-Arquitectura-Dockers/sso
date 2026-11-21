package edu.javeriana.sso.sso.compras;

import edu.javeriana.sso.sso.common.Resiliencia;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ProxyYoPago {

    /** SSO → YoPago: compras pendientes de pago. */
    public record CompraPendiente(String cedula, String numeroCompra, BigDecimal valor) {}
    /** YoPago → SSO: estado PENDIENTE | PAGADO (valorPagado solo si PAGADO). */
    public record EstadoPago(String numeroCompra, String cedula, String estado, BigDecimal valorPagado) {}

    private final RestClient http;
    private final Resiliencia resiliencia;

    public ProxyYoPago(@Qualifier("restClientYoPago") RestClient http, @Qualifier("resilienciaYoPago") Resiliencia resiliencia) {
        this.http = http;
        this.resiliencia = resiliencia;
    }

    public void enviarComprasPendientes(List<CompraPendiente> lote) {
        resiliencia.ejecutar(() -> http.post().uri("/api/pagos/solicitudes").body(lote).retrieve().toBodilessEntity());
    }

    public EstadoPago consultarEstadoPago(String numeroCompra) {
        return resiliencia.ejecutar(() -> http.get().uri("/api/pagos/solicitudes/{n}", numeroCompra)
                .retrieve().body(EstadoPago.class));
    }
}
