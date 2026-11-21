package edu.javeriana.sso.sso.ofertas;

import edu.javeriana.sso.sso.common.NegocioException;
import edu.javeriana.sso.sso.subastas.SrvSubastas;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SrvCarrito {

    public record ResultadoItem(Long subastaId, boolean ok, String mensaje) {}

    private final RepoCarrito repo;
    private final SrvSubastas subastas;
    private final SrvOfertas ofertas;

    public SrvCarrito(RepoCarrito repo, SrvSubastas subastas, SrvOfertas ofertas) {
        this.repo = repo;
        this.subastas = subastas;
        this.ofertas = ofertas;
    }

    public List<CarritoItem> listar(String cedula) { return repo.findByCedula(cedula); }

    @Transactional
    public CarritoItem agregar(String cedula, Long subastaId, BigDecimal valor) {
        subastas.obtener(subastaId);   // 404 si no existe
        if (valor == null || valor.signum() <= 0) throw NegocioException.invalida("El valor es obligatorio");
        CarritoItem item = repo.findByCedulaAndSubastaId(cedula, subastaId).orElse(null);
        if (item == null) return repo.save(new CarritoItem(cedula, subastaId, valor));
        item.setValor(valor);
        return item;
    }

    @Transactional
    public void quitar(String cedula, Long subastaId) {
        repo.findByCedulaAndSubastaId(cedula, subastaId).ifPresent(repo::delete);
    }

    /** Envía una oferta por cada ítem. Cada una va en su propia transacción: un ítem inválido no tumba a los demás. */
    public List<ResultadoItem> enviar(String cedula) {
        List<ResultadoItem> resultados = new ArrayList<>();
        for (CarritoItem item : repo.findByCedula(cedula)) {
            try {
                ofertas.ofertar(cedula, item.getSubastaId(), item.getValor());
                repo.delete(item);
                resultados.add(new ResultadoItem(item.getSubastaId(), true, "Oferta recibida"));
            } catch (NegocioException e) {
                resultados.add(new ResultadoItem(item.getSubastaId(), false, e.getMessage()));
            }
        }
        return resultados;
    }
}
