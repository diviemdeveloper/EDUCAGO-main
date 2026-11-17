package es.safareyes.educago.repositorios;

import es.safareyes.educago.dto.response.ParticipacionDto;
import es.safareyes.educago.modelo.EstadoInscripcion;
import es.safareyes.educago.modelo.Inscripcion;
import es.safareyes.educago.modelo.TipoInscripcion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface IInscripcionRepository extends JpaRepository<Inscripcion, Long> {

    Optional<Inscripcion> findByUsuarioIdAndEventoId(Long usuarioId, Long eventoId);

    long countByEventoIdAndEstado(Long eventoId, EstadoInscripcion estado);

    Optional<Inscripcion> findFirstByEventoIdAndEstadoOrderByCreadaEnAsc(Long eventoId, EstadoInscripcion estado);

    List<Inscripcion> findByEventoIdAndEstadoOrderByCreadaEnAsc(Long eventoId, EstadoInscripcion estado);

    List<Inscripcion> findByUsuarioEmailAndTipoOrderByEventoInicioAsc(String email, TipoInscripcion tipo);

    List<Inscripcion> findByUsuarioEmailOrderByEventoInicioAsc(String email);

    Page<Inscripcion> findByEventoId(Long eventoId, Pageable pageable);

    List<Inscripcion> findByEventoId(Long eventoId);

    @Query("""
            SELECT new es.safareyes.educago.dto.response.ParticipacionDto(
                e.categoria.nombre,
                COALESCE(u.curso.nombre, 'Sin curso'),
                COUNT(i)
            )
            FROM Inscripcion i
            JOIN i.evento e
            JOIN i.usuario u
            WHERE e.estado = es.safareyes.educago.modelo.EstadoEvento.FINALIZADO
              AND i.asistio = true
              AND e.inicio BETWEEN :desde AND :hasta
            GROUP BY e.categoria.nombre, u.curso.nombre
            ORDER BY e.categoria.nombre ASC, u.curso.nombre ASC
            """)
    List<ParticipacionDto> obtenerInformeParticipacion(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );
}