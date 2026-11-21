package edu.javeriana.sso.sso.compras;

import edu.javeriana.sso.sso.common.Resiliencia;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Aísla protocolo, reintentos y circuit breaker de la lógica de negocio. Aunque SSO sea monolito, OFAC es un sistema externo. */
@Component
public class ProxyOFAC {

    public record RespuestaOfac(String idValidacion, String cedula, String estado) {}
    private record Solicitud(String cedula) {}

    private final RestClient http;
    private final Resiliencia resiliencia;

    public ProxyOFAC(@Qualifier("restClientOfac") RestClient http, @Qualifier("resilienciaOfac") Resiliencia resiliencia) {
        this.http = http;
        this.resiliencia = resiliencia;
    }

    public RespuestaOfac validarCliente(String cedula) {
        return resiliencia.ejecutar(() -> http.post().uri("/api/ofac/validaciones")
                .body(new Solicitud(cedula)).retrieve().body(RespuestaOfac.class));
    }

    public RespuestaOfac consultarEstado(String idValidacion) {
        return resiliencia.ejecutar(() -> http.get().uri("/api/ofac/validaciones/{id}", idValidacion)
                .retrieve().body(RespuestaOfac.class));
    }
}
