package edu.javeriana.sso.sso.common;

import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.HttpClientErrorException;

/**
 * Reintentos con backoff exponencial + circuito abierto tras N fallos seguidos.
 * Aísla a GestionCompras de las caídas de red / indisponibilidad de OFAC y YoPago.
 */
public class Resiliencia {

    private static final Logger log = LoggerFactory.getLogger(Resiliencia.class);

    private final String nombre;
    private final int intentos;
    private final long backoffMs;
    private final int umbralFallos;
    private final long aperturaMs;

    private int fallosSeguidos;
    private long abiertoHasta;

    public Resiliencia(String nombre, int intentos, long backoffMs, int umbralFallos, long aperturaMs) {
        this.nombre = nombre;
        this.intentos = intentos;
        this.backoffMs = backoffMs;
        this.umbralFallos = umbralFallos;
        this.aperturaMs = aperturaMs;
    }

    public <T> T ejecutar(Supplier<T> operacion) {
        if (circuitoAbierto()) {
            throw new ServicioNoDisponibleException(nombre + ": circuito abierto, se reintentará más tarde");
        }
        RuntimeException ultimo = null;
        for (int i = 0; i < intentos; i++) {
            try {
                T r = operacion.get();
                registrarExito();
                return r;
            } catch (HttpClientErrorException e) {
                throw e;                      // 4xx: error nuestro, reintentar no ayuda
            } catch (RuntimeException e) {
                ultimo = e;
                log.warn("{}: intento {}/{} falló: {}", nombre, i + 1, intentos, e.getMessage());
                if (i < intentos - 1) dormir(backoffMs << i);
            }
        }
        registrarFallo();
        throw new ServicioNoDisponibleException(nombre + " no disponible", ultimo);
    }

    private synchronized boolean circuitoAbierto() {
        return System.currentTimeMillis() < abiertoHasta;
    }

    private synchronized void registrarExito() {
        fallosSeguidos = 0;
    }

    private synchronized void registrarFallo() {
        if (++fallosSeguidos >= umbralFallos) {
            abiertoHasta = System.currentTimeMillis() + aperturaMs;
            fallosSeguidos = 0;
            log.error("{}: circuito ABIERTO por {} ms", nombre, aperturaMs);
        }
    }

    private static void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
