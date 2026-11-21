package edu.javeriana.sso.sso.common;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Para demostrar el balanceo: devuelve el puerto de la instancia que respondió. Sin autenticación. */
@RestController
public class WSInstancia {
    private final String puerto;

    public WSInstancia(@Value("${server.port}") String puerto) {
        this.puerto = puerto;
    }

    @GetMapping("/api/instancia")
    public Map<String, String> instancia() {
        return Map.of("puerto", puerto);
    }
}
