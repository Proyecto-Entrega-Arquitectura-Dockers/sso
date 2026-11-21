package edu.javeriana.sso.sso.ofertas;

import edu.javeriana.sso.sso.common.Colas;
import edu.javeriana.sso.sso.common.Json;
import edu.javeriana.sso.sso.common.Mensajes.OfertaSuperada;
import edu.javeriana.sso.sso.common.Tx;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class Template_OfertaSup {
    private final RabbitTemplate rabbit;

    public Template_OfertaSup(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void publicar(OfertaSuperada evento) {
        String json = Json.aTexto(evento);
        Tx.despuesDeCommit(() -> rabbit.convertAndSend(Colas.OFERTA_SUPERADA, json));
    }
}
