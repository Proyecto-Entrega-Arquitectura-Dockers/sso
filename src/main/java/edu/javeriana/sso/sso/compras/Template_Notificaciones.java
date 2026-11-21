package edu.javeriana.sso.sso.compras;

import edu.javeriana.sso.sso.common.Colas;
import edu.javeriana.sso.sso.common.Json;
import edu.javeriana.sso.sso.common.Mensajes.Notificacion;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class Template_Notificaciones {
    private final RabbitTemplate rabbit;

    public Template_Notificaciones(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void correo(String cedula, String asunto, String mensaje) {
        rabbit.convertAndSend(Colas.NOTIFICACIONES, Json.aTexto(new Notificacion(cedula, "CORREO", asunto, mensaje)));
    }

    public void sms(String cedula, String asunto, String mensaje) {
        rabbit.convertAndSend(Colas.NOTIFICACIONES, Json.aTexto(new Notificacion(cedula, "SMS", asunto, mensaje)));
    }
}
