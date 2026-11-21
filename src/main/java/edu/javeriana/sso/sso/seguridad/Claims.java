package edu.javeriana.sso.sso.seguridad;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Contenido del token. SSO guarda correo/celular/dirección para poder notificar sin consultar DB_AUTH. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Claims(String cedula, String nombre, String rol, String correo, String celular,
                     String direccion, long exp) {}
