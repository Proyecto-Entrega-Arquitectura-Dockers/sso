package edu.javeriana.sso.sso.compras;

import edu.javeriana.sso.sso.common.Colas;
import edu.javeriana.sso.sso.common.Json;
import edu.javeriana.sso.sso.common.Mensajes.SubastaCerrada;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ListenerSubastaCerrada {
    private final SrvOrquestadorCompra orquestador;
    private final Template_Notificaciones notificaciones;

    public ListenerSubastaCerrada(SrvOrquestadorCompra orquestador, Template_Notificaciones notificaciones) {
        this.orquestador = orquestador;
        this.notificaciones = notificaciones;
    }

    @RabbitListener(queues = Colas.EVENTOS_SUBASTAS)
    public void recibir(String cuerpo) {
        SubastaCerrada ev;
        try {
            ev = Json.deTexto(cuerpo, SubastaCerrada.class);
        } catch (RuntimeException e) {
            throw new AmqpRejectAndDontRequeueException("JSON inválido: " + cuerpo, e);
        }
        if (!orquestador.registrarGanada(ev)) return;      // reentrega: ya se creó la compra y ya se avisó
        // Paso 2 del flujo: correo al ganador para que inicie la compra.
        String numero = SrvOrquestadorCompra.numeroDe(ev.subastaId());
        notificaciones.correo(ev.ganadorCedula(), "¡Ganó la subasta de " + ev.bienNombre() + "!",
                "Ganó la subasta de " + ev.bienNombre() + " con una oferta de $" + ev.valor().toPlainString()
                        + ". Ingrese a SSO e inicie la compra número " + numero + ".");
    }
}
