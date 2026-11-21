package edu.javeriana.sso.sso.subastas;

import java.time.Instant;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WSSubastas {

    /** Fechas en ISO-8601 con zona, p. ej. 2026-11-20T15:00:00Z */
    public record DatosSubasta(Long bienId, Instant fechaInicio, Instant fechaCierre) {}

    private final SrvSubastas srv;

    public WSSubastas(SrvSubastas srv) {
        this.srv = srv;
    }

    @GetMapping("/api/subastas")
    public List<Subasta> activas() { return srv.listarActivas(); }

    @GetMapping("/api/subastas/{id}")
    public Subasta obtener(@PathVariable Long id) { return srv.obtener(id); }

    @GetMapping("/api/admin/subastas")
    public List<Subasta> todas() { return srv.listarTodas(); }

    @PostMapping("/api/admin/subastas")
    public Subasta crear(@RequestBody DatosSubasta d) {
        return srv.crear(d.bienId(), d.fechaInicio(), d.fechaCierre());
    }

    @DeleteMapping("/api/admin/subastas/{id}")
    public void cancelar(@PathVariable Long id) { srv.cancelar(id); }
}
