package edu.javeriana.sso.sso.compras;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Revisa si el proceso de compra se completó (OFAC + pago + SIN + SEN). Cuando sí, marca la compra TERMINADA
 * y notifica al cliente. Corre en todas las instancias; el lease evita que dos revisen la misma compra.
 */
@Component
public class TimerRevisarProceso {
    private static final Logger log = LoggerFactory.getLogger(TimerRevisarProceso.class);

    private final SrvOrquestadorCompra orquestador;

    public TimerRevisarProceso(SrvOrquestadorCompra orquestador) {
        this.orquestador = orquestador;
    }

    @Scheduled(fixedDelayString = "${sso.timers.revisar-proceso-ms}")
    public void ejecutar() {
        for (Compra c : orquestador.porEstado(Compra.ENVIANDO_A_SISTEMAS)) {
            try {
                if (orquestador.tomar(c.getNumeroCompra())) orquestador.revisarProceso(c.getNumeroCompra());
            } catch (RuntimeException e) {
                log.error("Error revisando el proceso de la compra {}", c.getNumeroCompra(), e);
            }
        }
    }
}
