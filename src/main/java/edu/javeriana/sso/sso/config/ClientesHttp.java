package edu.javeriana.sso.sso.config;

import edu.javeriana.sso.sso.common.Resiliencia;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** Clientes HTTP hacia OFAC y YoPago, con timeouts cortos y una política de resiliencia por sistema. */
@Configuration
public class ClientesHttp {

    private static RestClient crear(String url) {
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(Duration.ofSeconds(2));
        f.setReadTimeout(Duration.ofSeconds(4));
        return RestClient.builder().baseUrl(url).requestFactory(f).build();
    }

    @Bean RestClient restClientOfac(@Value("${ofac.url}") String url) { return crear(url); }
    @Bean RestClient restClientYoPago(@Value("${yopago.url}") String url) { return crear(url); }

    @Bean Resiliencia resilienciaOfac(@Value("${sso.resiliencia.intentos}") int i, @Value("${sso.resiliencia.backoff-ms}") long b,
                                      @Value("${sso.resiliencia.umbral-fallos}") int u, @Value("${sso.resiliencia.apertura-ms}") long a) {
        return new Resiliencia("OFAC", i, b, u, a);
    }

    @Bean Resiliencia resilienciaYoPago(@Value("${sso.resiliencia.intentos}") int i, @Value("${sso.resiliencia.backoff-ms}") long b,
                                        @Value("${sso.resiliencia.umbral-fallos}") int u, @Value("${sso.resiliencia.apertura-ms}") long a) {
        return new Resiliencia("YoPago", i, b, u, a);
    }
}
