package edu.javeriana.sso.sso.notificaciones;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Canal SMS al celular del cliente. En modo simulado deja el mensaje en el log (aquí se conectaría el proveedor real). */
@Component
public class IntegraSMS {
    private static final Logger log = LoggerFactory.getLogger(IntegraSMS.class);
    private final String modo;

    public IntegraSMS(@Value("${sso.notificaciones.modo}") String modo) {
        this.modo = modo;
    }

    public void enviar(String celular, String mensaje) {
        if (!"simulado".equalsIgnoreCase(modo)) {
            throw new UnsupportedOperationException("Proveedor SMS real no configurado");
        }
        log.info("[SMS simulado] a {}: {}", celular, mensaje);
    }
}
