package edu.javeriana.sso.sso.ofertas;

import edu.javeriana.sso.sso.ofertas.SrvCarrito.ResultadoItem;
import edu.javeriana.sso.sso.seguridad.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Ofertas, carrito de subastas y suscripciones del cliente. La cédula siempre sale del token. */
@RestController
public class WSOfertas {

    public record DatosOferta(Long subastaId, BigDecimal valor) {}
    public record DatosSuscripcion(String categoria) {}

    static final String MENSAJE = "Su oferta fue recibida. Le llegará un mensaje al celular cuando ya sea posible continuar la compra.";

    private final SrvOfertas ofertas;
    private final SrvCarrito carrito;
    private final SrvSuscripcion suscripciones;

    public WSOfertas(SrvOfertas ofertas, SrvCarrito carrito, SrvSuscripcion suscripciones) {
        this.ofertas = ofertas;
        this.carrito = carrito;
        this.suscripciones = suscripciones;
    }

    /** No hay respuesta inmediata del resultado: solo hasta el cierre se sabe el ganador (202 Accepted). */
    @PostMapping("/api/ofertas")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, Object> ofertar(HttpServletRequest req, @RequestBody DatosOferta d) {
        Oferta o = ofertas.ofertar(Usuario.de(req).cedula(), d.subastaId(), d.valor());
        return Map.of("ofertaId", o.getId(), "mensaje", MENSAJE);
    }

    @GetMapping("/api/ofertas")
    public List<Oferta> misOfertas(HttpServletRequest req) { return ofertas.delCliente(Usuario.de(req).cedula()); }

    @GetMapping("/api/carrito")
    public List<CarritoItem> verCarrito(HttpServletRequest req) { return carrito.listar(Usuario.de(req).cedula()); }

    @PutMapping("/api/carrito")
    public CarritoItem agregar(HttpServletRequest req, @RequestBody DatosOferta d) {
        return carrito.agregar(Usuario.de(req).cedula(), d.subastaId(), d.valor());
    }

    @DeleteMapping("/api/carrito/{subastaId}")
    public void quitar(HttpServletRequest req, @PathVariable Long subastaId) {
        carrito.quitar(Usuario.de(req).cedula(), subastaId);
    }

    @PostMapping("/api/carrito/enviar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, Object> enviarCarrito(HttpServletRequest req) {
        List<ResultadoItem> r = carrito.enviar(Usuario.de(req).cedula());
        return Map.of("resultados", r, "mensaje", MENSAJE);
    }

    @GetMapping("/api/suscripciones")
    public List<Suscripcion> misSuscripciones(HttpServletRequest req) { return suscripciones.delCliente(Usuario.de(req).cedula()); }

    @PostMapping("/api/suscripciones")
    public Suscripcion suscribir(HttpServletRequest req, @RequestBody DatosSuscripcion d) {
        return suscripciones.suscribir(Usuario.de(req).cedula(), d.categoria());
    }

    @DeleteMapping("/api/suscripciones/{id}")
    public void cancelar(HttpServletRequest req, @PathVariable Long id) {
        suscripciones.cancelar(Usuario.de(req).cedula(), id);
    }
}
