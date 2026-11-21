package edu.javeriana.sso.sso.ofertas;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepoSuscripciones extends JpaRepository<Suscripcion, Long> {
    List<Suscripcion> findByCedula(String cedula);
    List<Suscripcion> findByCategoriaIgnoreCase(String categoria);
    boolean existsByCedulaAndCategoriaIgnoreCase(String cedula, String categoria);
}
