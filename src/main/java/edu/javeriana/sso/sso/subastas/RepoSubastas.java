package edu.javeriana.sso.sso.subastas;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface RepoSubastas extends JpaRepository<Subasta, Long> {

    List<Subasta> findByEstadoOrderByFechaCierreAsc(String estado);

    boolean existsByBienIdAndEstado(Long bienId, String estado);

    @Query("select s from Subasta s where s.estado = 'ACTIVA' and s.fechaCierre <= :ahora")
    List<Subasta> findVencidas(@Param("ahora") Instant ahora);

    /** Bloqueo de fila: serializa "ofertar" y "cerrar" aunque corran en instancias distintas. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Subasta s where s.id = :id")
    Optional<Subasta> buscarBloqueando(@Param("id") Long id);

    /** "Claim" atómico: devuelve 1 solo en la instancia que logra pasar la subasta a CERRANDO. */
    @Transactional
    @Modifying
    @Query("update Subasta s set s.estado = 'CERRANDO' where s.id = :id and s.estado = 'ACTIVA' and s.fechaCierre <= :ahora")
    int reclamarCierre(@Param("id") Long id, @Param("ahora") Instant ahora);
}
