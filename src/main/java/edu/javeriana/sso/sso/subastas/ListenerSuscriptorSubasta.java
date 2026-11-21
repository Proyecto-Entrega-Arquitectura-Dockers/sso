package edu.javeriana.sso.sso.subastas;

import edu.javeriana.sso.sso.common.Colas;
import edu.javeriana.sso.sso.common.Json;
import edu.javeriana.sso.sso.common.Mensajes.SubastaPublicada;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Recibe SubastaPublicada y pide a SrvSubastas avisar a los suscritos (uno por cliente, en NotificarSuscirptor). */
@Component
public class ListenerSuscriptorSubasta {
    private final SrvSubastas srv;

    public ListenerSuscriptorSubasta(SrvSubastas srv) {
        this.srv = srv;
    }

    @RabbitListener(queues = Colas.SUSCRIPTOR_SUBASTA)
    public void recibir(String cuerpo) {
        SubastaPublicada ev;
        try {
            ev = Json.deTexto(cuerpo, SubastaPublicada.class);
        } catch (RuntimeException e) {
            throw new AmqpRejectAndDontRequeueException("JSON inválido: " + cuerpo, e);
        }
        srv.avisarSuscriptores(ev);
    }
}
