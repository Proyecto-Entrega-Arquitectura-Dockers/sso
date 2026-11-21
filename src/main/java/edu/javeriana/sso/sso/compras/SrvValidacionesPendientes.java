package edu.javeriana.sso.sso.compras;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Reconsulta OFAC para las compras que quedaron ENPROCESO o sin respuesta (caída de red / OFAC indisponible) y,
 * si OFAC ya aprobó pero YoPago estaba caído, reintenta crear la solicitud de pago.
 */
@Service
public class SrvValidacionesPendientes {
    private static final Logger log = LoggerFactory.getLogger(SrvValidacionesPendientes.class);

    private final SrvOrquestadorCompra orquestador;

    public SrvValidacionesPendientes(SrvOrquestadorCompra orquestador) {
        this.orquestador = orquestador;
    }

    public void revisar() {
        for (Compra c : orquestador.porEstado(Compra.VALIDANDO_OFAC)) {
            try {
                if (orquestador.tomar(c.getNumeroCompra())) orquestador.avanzarValidacion(c.getNumeroCompra());
            } catch (RuntimeException e) {
                log.error("Error revisando validación de {}", c.getNumeroCompra(), e);
            }
        }
        for (Compra c : orquestador.porEstado(Compra.OFAC_APROBADA)) {
            try {
                if (orquestador.tomar(c.getNumeroCompra())) orquestador.crearSolicitudPago(c.getNumeroCompra());
            } catch (RuntimeException e) {
                log.error("Error creando solicitud de pago de {}", c.getNumeroCompra(), e);
            }
        }
    }
}
