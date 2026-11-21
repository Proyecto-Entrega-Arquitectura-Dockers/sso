package edu.javeriana.sso.sso.seguridad;

import jakarta.servlet.http.HttpServletRequest;

public final class Usuario {
    private Usuario() {}

    public static Claims de(HttpServletRequest req) {
        return (Claims) req.getAttribute(AuthFilter.ATRIBUTO);
    }
}
