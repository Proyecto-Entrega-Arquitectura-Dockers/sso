package edu.javeriana.sso.sso.ofertas;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepoOfertas extends JpaRepository<Oferta, Long> {
    Optional<Oferta> findFirstBySubastaIdAndEstado(Long subastaId, String estado);
    List<Oferta> findBySubastaId(Long subastaId);
    List<Oferta> findByCedulaOrderByFechaDesc(String cedula);
}
