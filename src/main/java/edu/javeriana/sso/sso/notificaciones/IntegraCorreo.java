package edu.javeriana.sso.sso.notificaciones;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Canal correo electrónico. En modo simulado deja el mensaje en el log (aquí se conectaría SMTP). */
@Component
public class IntegraCorreo {
    private static final Logger log = LoggerFactory.getLogger(IntegraCorreo.class);
    private final String modo;

    public IntegraCorreo(@Value("${sso.notificaciones.modo}") String modo) {
        this.modo = modo;
    }

    public void enviar(String correo, String asunto, String mensaje) {
        if (!"simulado".equalsIgnoreCase(modo)) {
            throw new UnsupportedOperationException("Servidor SMTP real no configurado");
        }
        log.info("[CORREO simulado] a {} | {} | {}", correo, asunto, mensaje);
    }
}
