package edu.javeriana.sso.sso.compras;

import edu.javeriana.sso.sso.common.Mensajes.RespuestaIntegracion;
import org.springframework.stereotype.Component;

/** Aplica la confirmación de SEN sobre el proceso de compra. */
@Component
public class ConfirmacionSEN {
    private final SrvOrquestadorCompra orquestador;

    public ConfirmacionSEN(SrvOrquestadorCompra orquestador) {
        this.orquestador = orquestador;
    }

    public void procesar(RespuestaIntegracion r) {
        orquestador.confirmarIntegracion(r);
    }
}
