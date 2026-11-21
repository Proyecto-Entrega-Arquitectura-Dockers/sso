package edu.javeriana.sso.sso.subastas;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Corre en TODAS las instancias; el claim atómico de SrvCierraSubasta evita cerrar dos veces. */
@Component
public class TimerCierreSubasta {
    private static final Logger log = LoggerFactory.getLogger(TimerCierreSubasta.class);

    private final SrvCierraSubasta srv;

    public TimerCierreSubasta(SrvCierraSubasta srv) {
        this.srv = srv;
    }

    @Scheduled(fixedDelayString = "${sso.timers.cierre-subasta-ms}")
    public void ejecutar() {
        for (Long id : srv.idsVencidas()) {
            try {
                srv.cerrar(id);          // llamada a través del proxy: la transacción sí aplica
            } catch (RuntimeException e) {
                log.error("No se pudo cerrar la subasta {}", id, e);
            }
        }
    }
}
