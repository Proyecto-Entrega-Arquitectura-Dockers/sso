package edu.javeriana.sso.sso.compras;

import edu.javeriana.sso.sso.common.Colas;
import edu.javeriana.sso.sso.common.Json;
import edu.javeriana.sso.sso.common.Mensajes.RespuestaIntegracion;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Consume la cola de respuesta de SIN. Con varias instancias de SSO, se reparten los mensajes (competing consumers). */
@Component
public class ListenerSIN {
    private final ConfirmacionSIN confirmacion;

    public ListenerSIN(ConfirmacionSIN confirmacion) {
        this.confirmacion = confirmacion;
    }

    @RabbitListener(queues = Colas.SIN_RESPUESTA)
    public void recibir(String cuerpo) {
        RespuestaIntegracion r;
        try {
            r = Json.deTexto(cuerpo, RespuestaIntegracion.class);
        } catch (RuntimeException e) {
            throw new AmqpRejectAndDontRequeueException("JSON inválido: " + cuerpo, e);
        }
        confirmacion.procesar(r);
    }
}
