package edu.javeriana.sso.sso.compras;

import edu.javeriana.sso.sso.compras.ProxyYoPago.CompraPendiente;
import edu.javeriana.sso.sso.compras.ProxyYoPago.EstadoPago;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SrvPago {
    private final ProxyYoPago yoPago;

    public SrvPago(ProxyYoPago yoPago) {
        this.yoPago = yoPago;
    }

    /** Le dice a YoPago qué debe cobrar (idempotente por número de compra del lado de YoPago). */
    public void crearSolicitud(Compra c) {
        yoPago.enviarComprasPendientes(List.of(new CompraPendiente(c.getCedula(), c.getNumeroCompra(), c.getValorTotal())));
    }

    public EstadoPago consultar(String numeroCompra) { return yoPago.consultarEstadoPago(numeroCompra); }
}
