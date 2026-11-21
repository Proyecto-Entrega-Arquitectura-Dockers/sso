package edu.javeriana.sso.sso.bienes;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class wsBienes {

    public record DatosBien(String nombre, String descripcion, String categoria, BigDecimal valorMinimo) {}

    private final SrvCatalogo catalogo;
    private final SrvBienes bienes;

    public wsBienes(SrvCatalogo catalogo, SrvBienes bienes) {
        this.catalogo = catalogo;
        this.bienes = bienes;
    }

    // ---- Portal cliente ----
    @GetMapping("/api/catalogo")
    public List<Bien> buscar(@RequestParam(required = false) String texto, @RequestParam(required = false) String categoria) {
        return catalogo.buscar(texto, categoria);
    }

    @GetMapping("/api/catalogo/{id}")
    public Bien obtener(@PathVariable Long id) {
        return catalogo.obtener(id);
    }

    // ---- Portal administración ----
    @GetMapping("/api/admin/bienes")
    public List<Bien> listarTodos() {
        return bienes.listarTodos();
    }

    @PostMapping("/api/admin/bienes")
    public Bien crear(@RequestBody DatosBien d) {
        return bienes.crear(d.nombre(), d.descripcion(), d.categoria(), d.valorMinimo());
    }

    @PutMapping("/api/admin/bienes/{id}")
    public Bien actualizar(@PathVariable Long id, @RequestBody DatosBien d) {
        return bienes.actualizar(id, d.nombre(), d.descripcion(), d.categoria(), d.valorMinimo());
    }

    @DeleteMapping("/api/admin/bienes/{id}")
    public void desactivar(@PathVariable Long id) {
        bienes.desactivar(id);
    }
}
