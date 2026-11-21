package edu.javeriana.sso.sso.compras;

import edu.javeriana.sso.sso.common.Colas;
import edu.javeriana.sso.sso.common.Json;
import edu.javeriana.sso.sso.common.Mensajes.CompraPagada;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/** Publica la compra pagada hacia SEN (cola sen). */
@Component
public class Template_SEN {
    private final RabbitTemplate rabbit;

    public Template_SEN(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void publicar(CompraPagada compra) {
        rabbit.convertAndSend(Colas.SEN_DESPACHO, Json.aTexto(compra));
    }
}
