package edu.javeriana.sso.sso.common;

public class NegocioException extends RuntimeException {
    private final int estadoHttp;

    public NegocioException(int estadoHttp, String mensaje) {
        super(mensaje);
        this.estadoHttp = estadoHttp;
    }

    public int getEstadoHttp() { return estadoHttp; }

    public static NegocioException noExiste(String que) { return new NegocioException(404, que + " no existe"); }
    public static NegocioException invalida(String mensaje) { return new NegocioException(400, mensaje); }
    public static NegocioException conflicto(String mensaje) { return new NegocioException(409, mensaje); }
}
