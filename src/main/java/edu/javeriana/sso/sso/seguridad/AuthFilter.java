package edu.javeriana.sso.sso.seguridad;

import edu.javeriana.sso.sso.clientes.SrvClientes;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Valida el token (emitido por el Autenticador) en cada petición. Sin estado: sirve con cualquier instancia. */
@Component
public class AuthFilter extends OncePerRequestFilter {

    public static final String ATRIBUTO = "sso.claims";

    private final String secreto;
    private final SrvClientes clientes;

    public AuthFilter(@Value("${sso.seguridad.secreto}") String secreto, SrvClientes clientes) {
        this.secreto = secreto;
        this.clientes = clientes;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        String path = req.getRequestURI();
        return !path.startsWith("/api/")
                || path.equals("/api/instancia")
                || "OPTIONS".equalsIgnoreCase(req.getMethod());     // preflight CORS
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String h = req.getHeader("Authorization");
        Optional<Claims> claims = (h != null && h.startsWith("Bearer "))
                ? TokenUtil.verificar(h.substring(7), secreto) : Optional.empty();
        if (claims.isEmpty()) {
            responder(res, 401, "Token ausente, inválido o vencido");
            return;
        }
        if (req.getRequestURI().startsWith("/api/admin/") && !"ADMIN".equals(claims.get().rol())) {
            responder(res, 403, "Requiere rol ADMIN");
            return;
        }
        clientes.asegurar(claims.get());
        req.setAttribute(ATRIBUTO, claims.get());
        chain.doFilter(req, res);
    }

    private static void responder(HttpServletResponse res, int estado, String mensaje) throws IOException {
        res.setStatus(estado);
        res.setContentType("application/json;charset=UTF-8");
        res.getOutputStream().write(("{\"error\":\"" + mensaje + "\"}").getBytes(StandardCharsets.UTF_8));
    }
}
