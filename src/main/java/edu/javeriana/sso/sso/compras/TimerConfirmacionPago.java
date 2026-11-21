package edu.javeriana.sso.sso.compras;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Reconsulta a YoPago el estado de las compras que esperan pago (no hay espera bloqueante ni cola para esto). */
@Component
public class TimerConfirmacionPago {
    private static final Logger log = LoggerFactory.getLogger(TimerConfirmacionPago.class);

    private final SrvOrquestadorCompra orquestador;

    public TimerConfirmacionPago(SrvOrquestadorCompra orquestador) {
        this.orquestador = orquestador;
    }

    @Scheduled(fixedDelayString = "${sso.timers.confirmacion-pago-ms}")
    public void ejecutar() {
        for (Compra c : orquestador.porEstado(Compra.ESPERANDO_PAGO)) {
            try {
                if (orquestador.tomar(c.getNumeroCompra())) orquestador.confirmarPago(c.getNumeroCompra());
            } catch (RuntimeException e) {
                log.error("Error confirmando pago de {}", c.getNumeroCompra(), e);
            }
        }
    }
}
