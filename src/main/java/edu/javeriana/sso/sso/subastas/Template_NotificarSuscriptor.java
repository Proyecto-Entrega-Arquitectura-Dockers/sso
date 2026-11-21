package edu.javeriana.sso.sso.subastas;

import edu.javeriana.sso.sso.common.Colas;
import edu.javeriana.sso.sso.common.Json;
import edu.javeriana.sso.sso.common.Mensajes.AvisoSuscriptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/** Publica en RabbitMQ_NotificarSuscirptor un aviso por cada cliente suscrito (lo envía Notificaciones). */
@Component
public class Template_NotificarSuscriptor {
    private final RabbitTemplate rabbit;

    public Template_NotificarSuscriptor(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void publicar(AvisoSuscriptor aviso) {
        rabbit.convertAndSend(Colas.NOTIFICAR_SUSCRIPTOR, Json.aTexto(aviso));
    }
}
