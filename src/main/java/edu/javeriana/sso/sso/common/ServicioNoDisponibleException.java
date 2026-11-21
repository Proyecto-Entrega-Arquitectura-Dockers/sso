package edu.javeriana.sso.sso.common;

public class ServicioNoDisponibleException extends RuntimeException {
    public ServicioNoDisponibleException(String mensaje) { super(mensaje); }
    public ServicioNoDisponibleException(String mensaje, Throwable causa) { super(mensaje, causa); }
}
