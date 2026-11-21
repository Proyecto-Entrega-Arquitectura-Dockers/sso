package edu.javeriana.sso.sso.notificaciones;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

/** Registro de lo enviado (RepoNotificaciones). */
@Entity
public class NotificacionEnviada {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String cedula;
    private String canal;       // SMS | CORREO
    private String destino;     // celular o correo
    private String asunto;
    @Column(length = 2000)
    private String mensaje;
    private String estado;      // ENVIADA | SIN_DESTINO
    private Instant fecha;

    protected NotificacionEnviada() {}

    public NotificacionEnviada(String cedula, String canal, String destino, String asunto, String mensaje, String estado) {
        this.cedula = cedula; this.canal = canal; this.destino = destino; this.asunto = asunto;
        this.mensaje = mensaje; this.estado = estado; this.fecha = Instant.now();
    }

    public Long getId() { return id; }
    public String getCedula() { return cedula; }
    public String getCanal() { return canal; }
    public String getDestino() { return destino; }
    public String getAsunto() { return asunto; }
    public String getMensaje() { return mensaje; }
    public String getEstado() { return estado; }
    public Instant getFecha() { return fecha; }
}
