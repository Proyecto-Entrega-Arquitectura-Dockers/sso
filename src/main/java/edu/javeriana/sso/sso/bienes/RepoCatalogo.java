package edu.javeriana.sso.sso.bienes;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Consultas de solo lectura del catálogo (bienes activos). */
public interface RepoCatalogo extends JpaRepository<Bien, Long> {
    List<Bien> findByActivoTrueAndNombreContainingIgnoreCase(String texto);
    List<Bien> findByActivoTrueAndCategoriaIgnoreCaseAndNombreContainingIgnoreCase(String categoria, String texto);
}
