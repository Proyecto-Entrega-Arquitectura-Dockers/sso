package edu.javeriana.sso.sso.subastas;

import edu.javeriana.sso.sso.common.Colas;
import edu.javeriana.sso.sso.common.Json;
import edu.javeriana.sso.sso.common.Mensajes.SubastaCerrada;
import edu.javeriana.sso.sso.common.Tx;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/** Publica SubastaCerrada en RabbitMQ_EventosSubastas (la consume GestionCompras). */
@Component
public class Template_EventosSubastas {
    private final RabbitTemplate rabbit;

    public Template_EventosSubastas(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void publicar(SubastaCerrada evento) {
        String json = Json.aTexto(evento);
        Tx.despuesDeCommit(() -> rabbit.convertAndSend(Colas.EVENTOS_SUBASTAS, json));
    }
}
