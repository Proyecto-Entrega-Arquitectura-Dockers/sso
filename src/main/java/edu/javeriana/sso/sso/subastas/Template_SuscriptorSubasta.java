package edu.javeriana.sso.sso.subastas;

import edu.javeriana.sso.sso.common.Colas;
import edu.javeriana.sso.sso.common.Json;
import edu.javeriana.sso.sso.common.Mensajes.SubastaPublicada;
import edu.javeriana.sso.sso.common.Tx;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/** Publica SubastaPublicada para avisar a los clientes suscritos a esa categoría. */
@Component
public class Template_SuscriptorSubasta {
    private final RabbitTemplate rabbit;

    public Template_SuscriptorSubasta(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void publicar(SubastaPublicada evento) {
        String json = Json.aTexto(evento);
        Tx.despuesDeCommit(() -> rabbit.convertAndSend(Colas.SUSCRIPTOR_SUBASTA, json));
    }
}
