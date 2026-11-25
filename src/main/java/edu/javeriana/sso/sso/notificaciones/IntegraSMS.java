package edu.javeriana.sso.sso.notificaciones;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Canal SMS al celular del cliente. En modo simulado deja el mensaje en el log (aquí se conectaría el proveedor real). */
@Component
public class IntegraSMS {
    private static final Logger log = LoggerFactory.getLogger(IntegraSMS.class);
    public void enviar(String celular, String mensaje) {
        // No hay proveedor de SMS real: las notificaciones al cliente van por correo.
        log.info("[SMS simulado] a {}: {}", celular, mensaje);
    }
}
