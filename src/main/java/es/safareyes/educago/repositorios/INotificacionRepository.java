package es.safareyes.educago.repositorios;

import es.safareyes.educago.modelo.Notificacion;
import es.safareyes.educago.modelo.TipoNotificacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface INotificacionRepository extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findByUsuarioIdOrderByCreadaEnDesc(Long usuarioId);

    // Q6-2: Paginación de notificaciones del usuario autenticado
    Page<Notificacion> findByUsuarioIdOrderByCreadaEnDesc(Long usuarioId, Pageable pageable);

    // Idempotencia para recordatorios 24h y 1h (Caso 3)
    boolean existsByUsuarioIdAndRecursoIdAndTipo(Long usuarioId, Long recursoId, TipoNotificacion tipo);

    long countByUsuarioIdAndLeidaFalse(Long usuarioId);

    // Q4-3: Marcar todas las notificaciones de un usuario como leídas en una sola operación
    @Modifying(clearAutomatically = true)
    @Query("UPDATE Notificacion n SET n.leida = true WHERE n.usuario.id = :usuarioId AND n.leida = false")
    int marcarTodasComoLeidas(@Param("usuarioId") Long usuarioId);
}