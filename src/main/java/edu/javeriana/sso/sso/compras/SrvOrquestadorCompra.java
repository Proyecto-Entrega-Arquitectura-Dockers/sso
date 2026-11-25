package edu.javeriana.sso.sso.compras;

import edu.javeriana.sso.sso.clientes.RepoClientes;
import edu.javeriana.sso.sso.common.Mensajes.CompraPagada;
import edu.javeriana.sso.sso.common.Mensajes.ItemCompra;
import edu.javeriana.sso.sso.common.Mensajes.RespuestaIntegracion;
import edu.javeriana.sso.sso.common.Mensajes.SubastaCerrada;
import edu.javeriana.sso.sso.common.NegocioException;
import edu.javeriana.sso.sso.common.ServicioNoDisponibleException;
import edu.javeriana.sso.sso.compras.ProxyOFAC.RespuestaOfac;
import edu.javeriana.sso.sso.compras.ProxyYoPago.EstadoPago;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

/**
 * Orquesta el proceso de compra de UN bien ganado:
 * PENDIENTE_INICIO → VALIDANDO_OFAC → OFAC_APROBADA → ESPERANDO_PAGO → ENVIANDO_A_SISTEMAS → TERMINADA.
 * Cada paso es idempotente y avanza con una transición condicional; si algo falla, el estado queda donde estaba
 * y el timer correspondiente reintenta. (Nota de diseño: la escritura en BD y la publicación en la cola no son
 * atómicas —"dual write"—; TimerRevisarProceso lo compensa reenviando a SIN/SEN, que son idempotentes.)
 */
@Service
public class SrvOrquestadorCompra {
    private static final Logger log = LoggerFactory.getLogger(SrvOrquestadorCompra.class);

    private final RepoProcesoCompra repo;
    private final RepoClientes clientes;
    private final SrvValidacionLegal validacion;
    private final SrvPago pago;
    private final Template_SIN templateSin;
    private final Template_SEN templateSen;
    private final Template_Notificaciones notificaciones;
    private final BigDecimal impuesto;       // 0.19
    private final String urlPagoPublica;
    private final long leaseSegundos;
    private final long reenvioSegundos;

    public SrvOrquestadorCompra(RepoProcesoCompra repo, RepoClientes clientes, SrvValidacionLegal validacion, SrvPago pago,
                                Template_SIN templateSin, Template_SEN templateSen, Template_Notificaciones notificaciones,
                                @Value("${sso.impuesto-porcentaje}") int impuestoPct,
                                @Value("${yopago.url-publica}") String urlPagoPublica,
                                @Value("${sso.timers.lease-segundos}") long leaseSegundos,
                                @Value("${sso.timers.reenvio-integracion-segundos}") long reenvioSegundos) {
        this.repo = repo;
        this.clientes = clientes;
        this.validacion = validacion;
        this.pago = pago;
        this.templateSin = templateSin;
        this.templateSen = templateSen;
        this.notificaciones = notificaciones;
        this.impuesto = BigDecimal.valueOf(impuestoPct).movePointLeft(2);
        this.urlPagoPublica = urlPagoPublica;
        this.leaseSegundos = leaseSegundos;
        this.reenvioSegundos = reenvioSegundos;
    }

    // ------------------------------------------------------------------ consultas

    public List<Compra> delCliente(String cedula) { return repo.findByCedulaOrderByCreadaEnDesc(cedula); }

    public Compra obtenerDelCliente(String numero, String cedula) {
        return repo.findById(numero).filter(c -> c.getCedula().equals(cedula))
                .orElseThrow(() -> NegocioException.noExiste("La compra"));
    }

    // ------------------------------------------------------------------ paso 2→3: ganó la subasta

    /** ListenerSubastaCerrada: una fila por bien ganado. Idempotente (la reentrega no duplica). Devuelve true si la creó ahora. */
    public boolean registrarGanada(SubastaCerrada ev) {
        String numero = numeroDe(ev.subastaId());
        if (repo.existsById(numero)) return false;
        BigDecimal total = ev.valor().multiply(BigDecimal.ONE.add(impuesto)).setScale(2, RoundingMode.HALF_UP);
        repo.save(new Compra(numero, ev.subastaId(), ev.bienId(), ev.bienNombre(), ev.ganadorCedula(), ev.valor(), total));
        log.info("Compra {} creada para {} por {}", numero, ev.ganadorCedula(), total);
        return true;
    }

    public static String numeroDe(Long subastaId) { return "C-" + subastaId; }

    // ------------------------------------------------------------------ paso 3: el cliente inicia la compra

    public Compra iniciar(String numero, String cedula) {
        obtenerDelCliente(numero, cedula);
        Instant ahora = Instant.now();
        if (repo.transicion(numero, Compra.PENDIENTE_INICIO, Compra.VALIDANDO_OFAC, ahora) == 1) {
            repo.tomarLease(numero, ahora, ahora.plusSeconds(leaseSegundos));
            avanzarValidacion(numero);
        }
        return repo.findById(numero).orElseThrow();
    }

    /** Valida contra OFAC (primera vez) o reconsulta (si ya hay idValidacion). Lo llama iniciar() y TimerRevisarValidaciones. */
    public void avanzarValidacion(String numero) {
        Compra c = repo.findById(numero).orElse(null);
        if (c == null || !Compra.VALIDANDO_OFAC.equals(c.getEstado())) return;
        try {
            RespuestaOfac r;
            if (c.getIdValidacionOfac() == null) {
                r = validacion.validar(c.getCedula());
                repo.guardarValidacion(numero, r.idValidacion());
            } else {
                r = validacion.consultar(c.getIdValidacionOfac());
            }
            switch (r.estado()) {
                case "APROBADO" -> {
                    if (repo.transicion(numero, Compra.VALIDANDO_OFAC, Compra.OFAC_APROBADA, Instant.now()) == 1) {
                        crearSolicitudPago(numero);
                    }
                }
                case "RECHAZADO" -> {
                    if (repo.transicion(numero, Compra.VALIDANDO_OFAC, Compra.OFAC_RECHAZADA, Instant.now()) == 1) {
                        notificaciones.correo(c.getCedula(), "Compra " + numero,
                                "No fue posible continuar con la compra " + numero + " (validación legal no aprobada).");
                    }
                }
                default -> log.info("OFAC aún ENPROCESO para la compra {}", numero);   // el timer reconsulta
            }
        } catch (ServicioNoDisponibleException e) {
            log.warn("OFAC no disponible para la compra {}; se reintenta: {}", numero, e.getMessage());
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("OFAC no conoce la validación de {}; se vuelve a solicitar", numero);
            repo.guardarValidacion(numero, null);
        }
    }

    // ------------------------------------------------------------------ paso 4: OFAC aprobó → URL de pago

    /** Lo llama avanzarValidacion() y TimerRevisarProceso (si YoPago estaba caído). */
    public void crearSolicitudPago(String numero) {
        Compra c = repo.findById(numero).orElse(null);
        if (c == null || !Compra.OFAC_APROBADA.equals(c.getEstado())) return;
        try {
            pago.crearSolicitud(c);
        } catch (ServicioNoDisponibleException e) {
            log.warn("YoPago no disponible para la compra {}; se reintenta: {}", numero, e.getMessage());
            return;
        }
        String url = urlPagoPublica + (urlPagoPublica.contains("?") ? "&" : "?") + "compra=" + numero;
        repo.guardarUrlPago(numero, url);
        if (repo.transicion(numero, Compra.OFAC_APROBADA, Compra.ESPERANDO_PAGO, Instant.now()) == 1) {
            notificaciones.correo(c.getCedula(), "Compra " + numero,
                    "Ya puede continuar su compra " + numero + " (" + c.getBienNombre() + "). Valor a pagar: $"
                            + c.getValorTotal().toPlainString() + " (oferta + impuestos). Pague en: " + url);
        }
    }

    // ------------------------------------------------------------------ paso 5-6: ¿ya pagó?

    /** Lo llama TimerConfirmacionPago. */
    public void confirmarPago(String numero) {
        Compra c = repo.findById(numero).orElse(null);
        if (c == null || !Compra.ESPERANDO_PAGO.equals(c.getEstado())) return;
        try {
            EstadoPago e = pago.consultar(numero);
            if ("PAGADO".equals(e.estado()) && e.valorPagado() != null && e.valorPagado().compareTo(c.getValorTotal()) >= 0) {
                repo.registrarPago(numero, e.valorPagado());
                if (repo.transicion(numero, Compra.ESPERANDO_PAGO, Compra.ENVIANDO_A_SISTEMAS, Instant.now()) == 1) {
                    publicarIntegraciones(repo.findById(numero).orElseThrow(), true, true);
                }
            } else if ("PAGADO".equals(e.estado())) {
                log.warn("Compra {}: pagó {} pero se esperaban {}", numero, e.valorPagado(), c.getValorTotal());
            }
        } catch (ServicioNoDisponibleException e) {
            log.warn("YoPago no disponible al revisar el pago de {}: {}", numero, e.getMessage());
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("YoPago no conoce la compra {}; se vuelve a enviar la solicitud", numero);
            try { pago.crearSolicitud(c); } catch (ServicioNoDisponibleException ignorada) { /* siguiente vuelta */ }
        }
    }

    // ------------------------------------------------------------------ paso 7: a SIN y SEN

    private void publicarIntegraciones(Compra c, boolean aSin, boolean aSen) {
        String direccion = clientes.findById(c.getCedula()).map(x -> x.getDireccion()).orElse(null);
        CompraPagada msg = new CompraPagada(c.getNumeroCompra(), c.getCedula(),
                List.of(new ItemCompra(String.valueOf(c.getBienId()), 1)), c.getValorPagado(), direccion);
        if (aSin) templateSin.publicar(msg);
        if (aSen) templateSen.publicar(msg);
    }

    /** Lo llama TimerRevisarProceso: si una compra pagada no logra confirmación de SIN/SEN, reenvía lo que falte (ellos son idempotentes). */
    public void reenviarIntegracionesPendientes(String numero) {
        Compra c = repo.findById(numero).orElse(null);
        if (c == null || !Compra.ENVIANDO_A_SISTEMAS.equals(c.getEstado())) return;
        publicarIntegraciones(c, !c.isSinConfirmado(), !c.isSenConfirmado());
        repo.refrescar(numero, Instant.now());
        log.info("Compra {}: reenviada a {}{}", numero, c.isSinConfirmado() ? "" : "SIN ", c.isSenConfirmado() ? "" : "SEN");
    }

    // ------------------------------------------------------------------ paso 8: confirman SIN y SEN

    /** ConfirmacionSIN / ConfirmacionSEN: registra que ese sistema recibió la compra (o que falló). */
    public void confirmarIntegracion(RespuestaIntegracion r) {
        String numero = r.numeroCompra();
        if (numero == null || !repo.existsById(numero)) {
            log.warn("Respuesta de {} para una compra desconocida: {}", r.sistema(), numero);
            return;
        }
        if (!"OK".equals(r.estado())) {
            if (repo.marcarErrorIntegracion(numero, r.sistema() + ": " + r.detalle(), Instant.now()) == 1) {
                log.error("Compra {} en ERROR_INTEGRACION ({}: {})", numero, r.sistema(), r.detalle());
            }
            return;
        }
        // Solo se registra la confirmación; quien declara terminado el proceso es TimerRevisarProceso (revisarProceso).
        if ("SIN".equals(r.sistema())) repo.marcarSin(numero); else repo.marcarSen(numero);
    }

    /**
     * Lo llama TimerRevisarProceso. Verifica que el proceso completo esté cumplido —OFAC aprobada, pago recibido,
     * SIN y SEN confirmados—; si lo está, marca la compra TERMINADA y avisa al celular del cliente (una sola vez).
     * Si no, y lleva tiempo sin avanzar, reenvía a SIN/SEN lo que falte (ambos son idempotentes).
     */
    public void revisarProceso(String numero) {
        Compra c = repo.findById(numero).orElse(null);
        if (c == null || !Compra.ENVIANDO_A_SISTEMAS.equals(c.getEstado())) return;
        boolean ofac = c.getIdValidacionOfac() != null;            // llegó hasta aquí solo si OFAC aprobó
        boolean pagada = c.getValorPagado() != null;
        if (ofac && pagada && c.isSinConfirmado() && c.isSenConfirmado()) {
            if (repo.terminarSiCompleta(numero, Instant.now()) == 1) {
                notificaciones.correo(c.getCedula(), "Compra " + numero,
                        "Su compra " + numero + " (" + c.getBienNombre() + ") fue realizada. Su envío quedó programado.");
                log.info("Compra {} TERMINADA", numero);
            }
        } else if (c.getActualizadaEn().isBefore(Instant.now().minusSeconds(reenvioSegundos))) {
            reenviarIntegracionesPendientes(numero);
        }
    }

    // ------------------------------------------------------------------ apoyo para los timers

    /** Lease: solo una instancia procesa una compra a la vez (los timers corren en todas). */
    public boolean tomar(String numero) {
        Instant ahora = Instant.now();
        return repo.tomarLease(numero, ahora, ahora.plusSeconds(leaseSegundos)) == 1;
    }

    public List<Compra> porEstado(String estado) { return repo.findByEstado(estado); }

    public Optional<Compra> buscar(String numero) { return repo.findById(numero); }
}
