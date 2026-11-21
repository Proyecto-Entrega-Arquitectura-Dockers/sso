package edu.javeriana.sso.sso.bienes;

import edu.javeriana.sso.sso.common.NegocioException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

/** Consulta del catálogo. GestionOfertas y GestionSubastas la llaman en memoria (valor mínimo, datos del bien). */
@Service
public class SrvCatalogo {
    private final RepoCatalogo repo;

    public SrvCatalogo(RepoCatalogo repo) {
        this.repo = repo;
    }

    public List<Bien> buscar(String texto, String categoria) {
        String t = texto == null ? "" : texto.trim();
        return (categoria == null || categoria.isBlank())
                ? repo.findByActivoTrueAndNombreContainingIgnoreCase(t)
                : repo.findByActivoTrueAndCategoriaIgnoreCaseAndNombreContainingIgnoreCase(categoria.trim(), t);
    }

    public Bien obtener(Long id) {
        return repo.findById(id).filter(Bien::isActivo).orElseThrow(() -> NegocioException.noExiste("El bien"));
    }

    public BigDecimal valorMinimo(Long bienId) {
        return obtener(bienId).getValorMinimo();
    }
}
