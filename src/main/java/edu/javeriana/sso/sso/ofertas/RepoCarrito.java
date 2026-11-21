package edu.javeriana.sso.sso.ofertas;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepoCarrito extends JpaRepository<CarritoItem, Long> {
    List<CarritoItem> findByCedula(String cedula);
    Optional<CarritoItem> findByCedulaAndSubastaId(String cedula, Long subastaId);
}
