package edu.javeriana.sso.sso.clientes;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Datos de contacto del cliente tomados de su token; permiten notificar desde timers/colas sin consultar DB_AUTH. */
@Entity
public class ClienteContacto {
    @Id
    private String cedula;
    private String nombre;
    private String correo;
    private String celular;
    private String direccion;

    protected ClienteContacto() {}

    public ClienteContacto(String cedula, String nombre, String correo, String celular, String direccion) {
        this.cedula = cedula; this.nombre = nombre; this.correo = correo; this.celular = celular; this.direccion = direccion;
    }

    public String getCedula() { return cedula; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getCelular() { return celular; }
    public String getDireccion() { return direccion; }
}
