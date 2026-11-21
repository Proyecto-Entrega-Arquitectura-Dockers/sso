package edu.javeriana.sso.sso.notificaciones;

import edu.javeriana.sso.sso.common.Colas;
import edu.javeriana.sso.sso.common.Mensajes.AvisoSuscriptor;
import edu.javeriana.sso.sso.common.Mensajes.Notificacion;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Envía por correo el aviso de una subasta nueva a un cliente suscrito a su categoría. */
@Component
public class ListenerNotiSuscrptor {
    private final SrvNotificaciones srv;

    public ListenerNotiSuscrptor(SrvNotificaciones srv) {
        this.srv = srv;
    }

    @RabbitListener(queues = Colas.NOTIFICAR_SUSCRIPTOR)
    public void recibir(String cuerpo) {
        AvisoSuscriptor a = ListenerNotificaciones.leer(cuerpo, AvisoSuscriptor.class);
        srv.enviar(new Notificacion(a.cedula(), "CORREO", "Nueva subasta: " + a.bienNombre(),
                "Se publicó una subasta de " + a.bienNombre() + " en la categoría " + a.categoria()
                        + " (subasta " + a.subastaId() + ")."));
    }
}
