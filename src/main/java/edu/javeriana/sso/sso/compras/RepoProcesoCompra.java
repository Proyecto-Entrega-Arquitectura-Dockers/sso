package edu.javeriana.sso.sso.compras;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * Con varias instancias de SSO y listeners/timers concurrentes, el estado de la compra se cambia SOLO con
 * actualizaciones condicionales (UPDATE ... WHERE estado = esperado): el resultado 1/0 dice quién ganó la carrera.
 * Nunca se hace save() de la entidad completa (pisaría las confirmaciones de SIN/SEN).
 */
public interface RepoProcesoCompra extends JpaRepository<Compra, String> {

    List<Compra> findByCedulaOrderByCreadaEnDesc(String cedula);
    List<Compra> findByEstado(String estado);
    List<Compra> findByEstadoAndActualizadaEnBefore(String estado, Instant antes);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Compra c set c.leaseHasta = :hasta where c.numeroCompra = :n and (c.leaseHasta is null or c.leaseHasta < :ahora)")
    int tomarLease(@Param("n") String numero, @Param("ahora") Instant ahora, @Param("hasta") Instant hasta);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Compra c set c.estado = :nuevo, c.actualizadaEn = :ahora where c.numeroCompra = :n and c.estado = :esperado")
    int transicion(@Param("n") String numero, @Param("esperado") String esperado, @Param("nuevo") String nuevo, @Param("ahora") Instant ahora);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Compra c set c.idValidacionOfac = :id where c.numeroCompra = :n")
    int guardarValidacion(@Param("n") String numero, @Param("id") String idValidacion);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Compra c set c.urlPago = :url where c.numeroCompra = :n")
    int guardarUrlPago(@Param("n") String numero, @Param("url") String url);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Compra c set c.valorPagado = :v where c.numeroCompra = :n")
    int registrarPago(@Param("n") String numero, @Param("v") BigDecimal valorPagado);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Compra c set c.sinConfirmado = true where c.numeroCompra = :n")
    int marcarSin(@Param("n") String numero);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Compra c set c.senConfirmado = true where c.numeroCompra = :n")
    int marcarSen(@Param("n") String numero);

    /** Pasa a TERMINADA solo si hay pago y ambos (SIN y SEN) confirmaron; devuelve 1 una única vez (quien la termina avisa al cliente). */
    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Compra c set c.estado = 'TERMINADA', c.actualizadaEn = :ahora where c.numeroCompra = :n and c.estado = 'ENVIANDO_A_SISTEMAS' and c.valorPagado is not null and c.sinConfirmado = true and c.senConfirmado = true")
    int terminarSiCompleta(@Param("n") String numero, @Param("ahora") Instant ahora);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Compra c set c.estado = 'ERROR_INTEGRACION', c.detalle = :d, c.actualizadaEn = :ahora where c.numeroCompra = :n and c.estado = 'ENVIANDO_A_SISTEMAS'")
    int marcarErrorIntegracion(@Param("n") String numero, @Param("d") String detalle, @Param("ahora") Instant ahora);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Compra c set c.actualizadaEn = :ahora where c.numeroCompra = :n")
    int refrescar(@Param("n") String numero, @Param("ahora") Instant ahora);
}
