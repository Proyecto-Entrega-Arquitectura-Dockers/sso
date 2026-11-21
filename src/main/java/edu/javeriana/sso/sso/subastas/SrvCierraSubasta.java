package edu.javeriana.sso.sso.subastas;

import edu.javeriana.sso.sso.bienes.SrvCatalogo;
import edu.javeriana.sso.sso.common.Mensajes.SubastaCerrada;
import edu.javeriana.sso.sso.ofertas.Oferta;
import edu.javeriana.sso.sso.ofertas.SrvOfertas;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SrvCierraSubasta {
    private static final Logger log = LoggerFactory.getLogger(SrvCierraSubasta.class);

    private final RepoSubastas repo;
    private final SrvOfertas ofertas;
    private final SrvCatalogo catalogo;
    private final Template_EventosSubastas template;

    public SrvCierraSubasta(RepoSubastas repo, SrvOfertas ofertas, SrvCatalogo catalogo, Template_EventosSubastas template) {
        this.repo = repo;
        this.ofertas = ofertas;
        this.catalogo = catalogo;
        this.template = template;
    }

    public List<Long> idsVencidas() {
        return repo.findVencidas(Instant.now()).stream().map(Subasta::getId).toList();
    }

    /** Solo la instancia que gana el claim cierra la subasta; las demás reciben 0 y salen. */
    @Transactional
    public void cerrar(Long subastaId) {
        if (repo.reclamarCierre(subastaId, Instant.now()) == 0) {
            return;
        }
        Subasta s = repo.buscarBloqueando(subastaId).orElseThrow();
        Optional<Oferta> ganadora = ofertas.ofertaGanadora(subastaId);   // llamada en memoria a GestionOfertas
        if (ganadora.isEmpty()) {
            s.setEstado(Subasta.DESIERTA);
            log.info("Subasta {} cerró sin ofertas", subastaId);
            return;
        }
        Oferta g = ganadora.get();
        ofertas.marcarResultado(subastaId, g.getId());
        s.setEstado(Subasta.CERRADA);
        s.setGanadorCedula(g.getCedula());
        s.setValorGanador(g.getValor());
        String nombre = catalogo.obtener(s.getBienId()).getNombre();
        template.publicar(new SubastaCerrada(subastaId, s.getBienId(), nombre, g.getCedula(), g.getValor()));
        log.info("Subasta {} cerrada, ganador {} con {}", subastaId, g.getCedula(), g.getValor());
    }
}
