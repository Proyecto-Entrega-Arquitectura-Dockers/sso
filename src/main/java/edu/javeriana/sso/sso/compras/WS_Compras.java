package edu.javeriana.sso.sso.compras;

import edu.javeriana.sso.sso.seguridad.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WS_Compras {

    public record CompraDto(String numeroCompra, Long subastaId, String bien, BigDecimal valorOferta, BigDecimal valorTotal,
                            String estado, String urlPago, BigDecimal valorPagado, boolean sinConfirmado,
                            boolean senConfirmado, String detalle, Instant creadaEn, Instant actualizadaEn) {
        static CompraDto de(Compra c) {
            return new CompraDto(c.getNumeroCompra(), c.getSubastaId(), c.getBienNombre(), c.getValorOferta(), c.getValorTotal(),
                    c.getEstado(), c.getUrlPago(), c.getValorPagado(), c.isSinConfirmado(), c.isSenConfirmado(),
                    c.getDetalle(), c.getCreadaEn(), c.getActualizadaEn());
        }
    }

    private final SrvOrquestadorCompra orquestador;

    public WS_Compras(SrvOrquestadorCompra orquestador) {
        this.orquestador = orquestador;
    }

    @GetMapping("/api/compras")
    public List<CompraDto> misCompras(HttpServletRequest req) {
        return orquestador.delCliente(Usuario.de(req).cedula()).stream().map(CompraDto::de).toList();
    }

    @GetMapping("/api/compras/{numero}")
    public CompraDto obtener(HttpServletRequest req, @PathVariable String numero) {
        return CompraDto.de(orquestador.obtenerDelCliente(numero, Usuario.de(req).cedula()));
    }

    /** Inicia el proceso de ese bien. Responde ya: el avance (OFAC, pago) llega al celular. */
    @PostMapping("/api/compras/{numero}/iniciar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, Object> iniciar(HttpServletRequest req, @PathVariable String numero) {
        Compra c = orquestador.iniciar(numero, Usuario.de(req).cedula());
        return Map.of("compra", CompraDto.de(c),
                "mensaje", "Estamos validando su compra. Le llegará un correo electrónico cuando pueda continuar.");
    }
}
