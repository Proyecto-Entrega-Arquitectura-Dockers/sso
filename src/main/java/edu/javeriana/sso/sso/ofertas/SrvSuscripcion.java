package edu.javeriana.sso.sso.ofertas;

import edu.javeriana.sso.sso.common.NegocioException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SrvSuscripcion {
    private final RepoSuscripciones repo;

    public SrvSuscripcion(RepoSuscripciones repo) {
        this.repo = repo;
    }

    public List<Suscripcion> delCliente(String cedula) { return repo.findByCedula(cedula); }

    @Transactional
    public Suscripcion suscribir(String cedula, String categoria) {
        if (categoria == null || categoria.isBlank()) throw NegocioException.invalida("La categoría es obligatoria");
        String cat = categoria.trim();
        if (repo.existsByCedulaAndCategoriaIgnoreCase(cedula, cat)) throw NegocioException.conflicto("Ya está suscrito a esa categoría");
        return repo.save(new Suscripcion(cedula, cat));
    }

    @Transactional
    public void cancelar(String cedula, Long id) {
        Suscripcion s = repo.findById(id).orElseThrow(() -> NegocioException.noExiste("La suscripción"));
        if (!s.getCedula().equals(cedula)) throw NegocioException.noExiste("La suscripción");
        repo.delete(s);
    }

    /** Para Notificaciones: cédulas suscritas a la categoría de una subasta recién publicada. */
    public List<String> suscriptoresDe(String categoria) {
        if (categoria == null) return List.of();
        return repo.findByCategoriaIgnoreCase(categoria).stream().map(Suscripcion::getCedula).distinct().toList();
    }
}
