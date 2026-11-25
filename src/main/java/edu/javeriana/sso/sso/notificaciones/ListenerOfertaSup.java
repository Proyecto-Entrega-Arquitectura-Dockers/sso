package edu.javeriana.sso.sso.notificaciones;

import edu.javeriana.sso.sso.common.Colas;
import edu.javeriana.sso.sso.common.Mensajes.Notificacion;
import edu.javeriana.sso.sso.common.Mensajes.OfertaSuperada;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ListenerOfertaSup {
    private final SrvNotificaciones srv;

    public ListenerOfertaSup(SrvNotificaciones srv) {
        this.srv = srv;
    }

    @RabbitListener(queues = Colas.OFERTA_SUPERADA)
    public void recibir(String cuerpo) {
        OfertaSuperada ev = ListenerNotificaciones.leer(cuerpo, OfertaSuperada.class);
        srv.enviar(new Notificacion(ev.cedulaSuperado(), "CORREO", "Oferta superada",
                "Su oferta por " + ev.bienNombre() + " fue superada. Nuevo valor: $" + ev.nuevoValor().toPlainString()
                        + ". Ingrese a SSO si desea ofertar de nuevo."));
    }
}
