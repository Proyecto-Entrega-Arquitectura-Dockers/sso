package edu.javeriana.sso.sso.subastas;

import edu.javeriana.sso.sso.bienes.Bien;
import edu.javeriana.sso.sso.bienes.SrvCatalogo;
import edu.javeriana.sso.sso.common.Mensajes.AvisoSuscriptor;
import edu.javeriana.sso.sso.common.Mensajes.SubastaPublicada;
import edu.javeriana.sso.sso.common.NegocioException;
import edu.javeriana.sso.sso.ofertas.SrvSuscripcion;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SrvSubastas {
    private final RepoSubastas repo;
    private final SrvCatalogo catalogo;
    private final Template_SuscriptorSubasta templateSuscriptor;
    private final Template_NotificarSuscriptor templateNotificar;
    private final SrvSuscripcion suscripciones;      // llamada en memoria a GestionOfertas

    public SrvSubastas(RepoSubastas repo, SrvCatalogo catalogo, Template_SuscriptorSubasta templateSuscriptor,
                       Template_NotificarSuscriptor templateNotificar, SrvSuscripcion suscripciones) {
        this.repo = repo;
        this.catalogo = catalogo;
        this.templateSuscriptor = templateSuscriptor;
        this.templateNotificar = templateNotificar;
        this.suscripciones = suscripciones;
    }

    @Transactional
    public Subasta crear(Long bienId, Instant inicio, Instant cierre) {
        Bien bien = catalogo.obtener(bienId);
        if (inicio == null || cierre == null || !cierre.isAfter(inicio)) {
            throw NegocioException.invalida("La fecha de cierre debe ser posterior a la de inicio");
        }
        if (!cierre.isAfter(Instant.now())) {
            throw NegocioException.invalida("La fecha de cierre ya pasó");
        }
        if (repo.existsByBienIdAndEstado(bienId, Subasta.ACTIVA)) {
            throw NegocioException.conflicto("El bien ya tiene una subasta activa");
        }
        Subasta s = repo.save(new Subasta(bienId, inicio, cierre));
        templateSuscriptor.publicar(new SubastaPublicada(s.getId(), bien.getId(), bien.getNombre(), bien.getCategoria()));
        return s;
    }

    /** Lo llama el listener de RabbitMQ_Suscriptor-Subasta: deja un aviso por cada cliente suscrito a la categoría. */
    public void avisarSuscriptores(SubastaPublicada ev) {
        for (String cedula : suscripciones.suscriptoresDe(ev.categoria())) {
            templateNotificar.publicar(new AvisoSuscriptor(cedula, ev.subastaId(), ev.bienNombre(), ev.categoria()));
        }
    }

    public List<Subasta> listarActivas() { return repo.findByEstadoOrderByFechaCierreAsc(Subasta.ACTIVA); }

    public List<Subasta> listarTodas() { return repo.findAll(); }

    public Subasta obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> NegocioException.noExiste("La subasta"));
    }

    /** Llamada en memoria desde GestionOfertas: bloquea la fila hasta el fin de la transacción. */
    public Subasta obtenerBloqueando(Long id) {
        return repo.buscarBloqueando(id).orElseThrow(() -> NegocioException.noExiste("La subasta"));
    }

    @Transactional
    public void cancelar(Long id) {
        Subasta s = obtenerBloqueando(id);
        if (!Subasta.ACTIVA.equals(s.getEstado())) {
            throw NegocioException.conflicto("Solo se cancelan subastas activas");
        }
        s.setEstado(Subasta.CANCELADA);
    }
}
