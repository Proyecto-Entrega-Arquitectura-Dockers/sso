package edu.javeriana.sso.sso.compras;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TimerRevisarValidaciones {
    private final SrvValidacionesPendientes srv;

    public TimerRevisarValidaciones(SrvValidacionesPendientes srv) {
        this.srv = srv;
    }

    @Scheduled(fixedDelayString = "${sso.timers.revisar-validaciones-ms}")
    public void ejecutar() { srv.revisar(); }
}
