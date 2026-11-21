package edu.javeriana.sso.sso.notificaciones;

import edu.javeriana.sso.sso.clientes.ClienteContacto;
import edu.javeriana.sso.sso.clientes.RepoClientes;
import edu.javeriana.sso.sso.common.Mensajes.Notificacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SrvNotificaciones {
    private static final Logger log = LoggerFactory.getLogger(SrvNotificaciones.class);

    private final RepoClientes clientes;
    private final RepoNotificaciones repo;
    private final IntegraSMS sms;
    private final IntegraCorreo correo;

    public SrvNotificaciones(RepoClientes clientes, RepoNotificaciones repo, IntegraSMS sms, IntegraCorreo correo) {
        this.clientes = clientes;
        this.repo = repo;
        this.sms = sms;
        this.correo = correo;
    }

    public void enviar(Notificacion n) {
        ClienteContacto c = clientes.findById(n.cedula()).orElse(null);
        boolean porSms = "SMS".equalsIgnoreCase(n.canal());
        String destino = c == null ? null : (porSms ? c.getCelular() : c.getCorreo());
        if (destino == null || destino.isBlank()) {
            // Sin datos de contacto no hay nada que reintentar: se registra y se sigue
            log.warn("Sin {} para el cliente {}; notificación omitida: {}", n.canal(), n.cedula(), n.asunto());
            repo.save(new NotificacionEnviada(n.cedula(), n.canal(), null, n.asunto(), n.mensaje(), "SIN_DESTINO"));
            return;
        }
        if (porSms) sms.enviar(destino, n.mensaje()); else correo.enviar(destino, n.asunto(), n.mensaje());
        repo.save(new NotificacionEnviada(n.cedula(), n.canal(), destino, n.asunto(), n.mensaje(), "ENVIADA"));
    }
}
