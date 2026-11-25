package edu.javeriana.sso.sso.notificaciones;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Canal correo electrónico. modo=smtp envía por el servidor SMTP configurado (spring.mail.*);
 * modo=simulado solo escribe en el log (útil en pruebas locales sin credenciales).
 */
@Component
public class IntegraCorreo {
    private static final Logger log = LoggerFactory.getLogger(IntegraCorreo.class);

    private final String modo;
    private final String remitente;
    private final String usuario;
    private final ObjectProvider<JavaMailSender> sender;

    public IntegraCorreo(@Value("${sso.notificaciones.modo}") String modo,
                         @Value("${sso.correo.remitente:}") String remitente,
                         @Value("${spring.mail.username:}") String usuario,
                         ObjectProvider<JavaMailSender> sender) {
        this.modo = modo;
        this.remitente = remitente;
        this.usuario = usuario;
        this.sender = sender;
    }

    @PostConstruct
    void verificar() {
        if ("simulado".equalsIgnoreCase(modo)) {
            log.warn("Correo en modo SIMULADO: no se envía nada real (SSO_CORREO_MODO=smtp para enviar)");
        } else if (usuario == null || usuario.isBlank()) {
            log.error("Correo en modo SMTP pero falta MAIL_USER/MAIL_PASS: los envíos van a fallar");
        } else {
            log.info("Correo por SMTP como {}", remitente.isBlank() ? usuario : remitente);
        }
    }

    public void enviar(String correo, String asunto, String mensaje) {
        if ("simulado".equalsIgnoreCase(modo)) {
            log.info("[CORREO simulado] a {} | {} | {}", correo, asunto, mensaje);
            return;
        }
        JavaMailSender js = sender.getIfAvailable();
        if (js == null) {
            throw new IllegalStateException("SMTP no configurado: define MAIL_HOST, MAIL_USER y MAIL_PASS");
        }
        SimpleMailMessage m = new SimpleMailMessage();
        m.setFrom(remitente.isBlank() ? usuario : remitente);
        m.setTo(correo);
        m.setSubject(asunto);
        m.setText(mensaje);
        js.send(m);   // si falla lanza MailException: el listener reintenta y luego descarta
        log.info("[CORREO enviado] a {} | {}", correo, asunto);
    }
}
