package edu.javeriana.sso.sso.compras;

import edu.javeriana.sso.sso.compras.ProxyOFAC.RespuestaOfac;
import org.springframework.stereotype.Service;

@Service
public class SrvValidacionLegal {
    private final ProxyOFAC ofac;

    public SrvValidacionLegal(ProxyOFAC ofac) {
        this.ofac = ofac;
    }

    public RespuestaOfac validar(String cedula) { return ofac.validarCliente(cedula); }

    public RespuestaOfac consultar(String idValidacion) { return ofac.consultarEstado(idValidacion); }
}
