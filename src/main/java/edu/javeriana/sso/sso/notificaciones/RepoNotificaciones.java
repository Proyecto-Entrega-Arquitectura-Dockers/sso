package edu.javeriana.sso.sso.notificaciones;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepoNotificaciones extends JpaRepository<NotificacionEnviada, Long> {
    List<NotificacionEnviada> findByCedulaOrderByFechaDesc(String cedula);
}
