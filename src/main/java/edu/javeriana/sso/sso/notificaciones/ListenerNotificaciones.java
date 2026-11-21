package edu.javeriana.sso.sso.notificaciones;

import edu.javeriana.sso.sso.common.Colas;
import edu.javeriana.sso.sso.common.Json;
import edu.javeriana.sso.sso.common.Mensajes.Notificacion;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ListenerNotificaciones {
    private final SrvNotificaciones srv;

    public ListenerNotificaciones(SrvNotificaciones srv) {
        this.srv = srv;
    }

    /** Avisos de GestionCompras (celular). */
    @RabbitListener(queues = Colas.NOTIFICACIONES)
    public void notificacion(String cuerpo) {
        srv.enviar(leer(cuerpo, Notificacion.class));
    }

    static <T> T leer(String cuerpo, Class<T> tipo) {
        try {
            return Json.deTexto(cuerpo, tipo);
        } catch (RuntimeException e) {
            throw new AmqpRejectAndDontRequeueException("JSON inválido: " + cuerpo, e);
        }
    }
}
