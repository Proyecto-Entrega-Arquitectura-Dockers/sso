package edu.javeriana.sso.sso.ofertas;

import edu.javeriana.sso.sso.bienes.Bien;
import edu.javeriana.sso.sso.bienes.SrvCatalogo;
import edu.javeriana.sso.sso.common.Mensajes.OfertaSuperada;
import edu.javeriana.sso.sso.common.NegocioException;
import edu.javeriana.sso.sso.subastas.Subasta;
import edu.javeriana.sso.sso.subastas.SrvSubastas;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SrvOfertas {
    private final RepoOfertas repo;
    private final SrvSubastas subastas;       // llamada en memoria: ¿sigue activa?
    private final SrvCatalogo catalogo;       // llamada en memoria: valor mínimo
    private final Template_OfertaSup templateSuperada;

    public SrvOfertas(RepoOfertas repo, SrvSubastas subastas, SrvCatalogo catalogo, Template_OfertaSup templateSuperada) {
        this.repo = repo;
        this.subastas = subastas;
        this.catalogo = catalogo;
        this.templateSuperada = templateSuperada;
    }

    /**
     * Registra la oferta. Bloquea la fila de la subasta, así que dos ofertas simultáneas (aunque lleguen a
     * instancias distintas) se evalúan una tras otra y siempre hay un único LIDER.
     */
    @Transactional
    public Oferta ofertar(String cedula, Long subastaId, BigDecimal valor) {
        if (valor == null || valor.signum() <= 0) throw NegocioException.invalida("El valor de la oferta es obligatorio");
        Subasta s = subastas.obtenerBloqueando(subastaId);
        if (!s.aceptaOfertas(Instant.now())) {
            throw NegocioException.conflicto("La subasta no está recibiendo ofertas");
        }
        Bien bien = catalogo.obtener(s.getBienId());
        if (valor.compareTo(bien.getValorMinimo()) < 0) {
            throw NegocioException.invalida("La oferta es menor al valor mínimo (" + bien.getValorMinimo() + ")");
        }

        Optional<Oferta> lider = repo.findFirstBySubastaIdAndEstado(subastaId, Oferta.LIDER);
        boolean superaAlLider = lider.isEmpty() || valor.compareTo(lider.get().getValor()) > 0;   // empate: gana la más antigua
        Oferta nueva = new Oferta(subastaId, s.getBienId(), cedula, valor,
                superaAlLider ? Oferta.LIDER : Oferta.SUPERADA, Instant.now());
        repo.save(nueva);

        if (superaAlLider && lider.isPresent()) {
            Oferta anterior = lider.get();
            anterior.setEstado(Oferta.SUPERADA);
            if (!anterior.getCedula().equals(cedula)) {
                templateSuperada.publicar(new OfertaSuperada(anterior.getCedula(), subastaId, bien.getNombre(), valor));
            }
        }
        return nueva;
    }

    public List<Oferta> delCliente(String cedula) { return repo.findByCedulaOrderByFechaDesc(cedula); }

    /** Para GestionSubastas al cerrar. */
    public Optional<Oferta> ofertaGanadora(Long subastaId) {
        return repo.findFirstBySubastaIdAndEstado(subastaId, Oferta.LIDER);
    }

    @Transactional
    public void marcarResultado(Long subastaId, Long ofertaGanadoraId) {
        for (Oferta o : repo.findBySubastaId(subastaId)) {
            o.setEstado(o.getId().equals(ofertaGanadoraId) ? Oferta.GANADORA : Oferta.PERDEDORA);
        }
    }
}
