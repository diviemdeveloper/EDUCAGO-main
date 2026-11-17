package es.safareyes.educago.repositorios;

import es.safareyes.educago.modelo.Notificacion;
import es.safareyes.educago.modelo.TipoNotificacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface INotificacionRepository extends JpaRepository<Notificacion, Long> {

    Page<Notificacion> findByUsuarioEmailOrderByCreadaEnDesc(String email, Pageable pageable);

    Page<Notificacion> findByUsuarioEmailAndLeidaFalseOrderByCreadaEnDesc(String email, Pageable pageable);

    boolean existsByUsuarioIdAndTipoAndRecursoAndRecursoId(
            Long usuarioId, TipoNotificacion tipo, String recurso, Long recursoId);
}