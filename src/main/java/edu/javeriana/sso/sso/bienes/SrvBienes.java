package edu.javeriana.sso.sso.bienes;

import edu.javeriana.sso.sso.common.NegocioException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gestión de bienes (portal de administración). */
@Service
public class SrvBienes {
    private final RepoBienes repo;

    public SrvBienes(RepoBienes repo) {
        this.repo = repo;
    }

    public List<Bien> listarTodos() { return repo.findAll(); }

    @Transactional
    public Bien crear(String nombre, String descripcion, String categoria, BigDecimal valorMinimo) {
        validar(nombre, valorMinimo);
        return repo.save(new Bien(nombre.trim(), descripcion, categoria, valorMinimo));
    }

    @Transactional
    public Bien actualizar(Long id, String nombre, String descripcion, String categoria, BigDecimal valorMinimo) {
        validar(nombre, valorMinimo);
        Bien b = repo.findById(id).orElseThrow(() -> NegocioException.noExiste("El bien"));
        b.setNombre(nombre.trim());
        b.setDescripcion(descripcion);
        b.setCategoria(categoria);
        b.setValorMinimo(valorMinimo);
        return b;
    }

    @Transactional
    public void desactivar(Long id) {
        repo.findById(id).orElseThrow(() -> NegocioException.noExiste("El bien")).setActivo(false);
    }

    private static void validar(String nombre, BigDecimal valorMinimo) {
        if (nombre == null || nombre.isBlank()) throw NegocioException.invalida("El nombre es obligatorio");
        if (valorMinimo == null || valorMinimo.signum() <= 0) throw NegocioException.invalida("El valor mínimo debe ser mayor que cero");
    }
}
