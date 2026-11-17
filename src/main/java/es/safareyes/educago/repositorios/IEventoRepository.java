package es.safareyes.educago.repositorios;

import es.safareyes.educago.dto.response.EventoCalendarioView;
import es.safareyes.educago.modelo.EstadoEvento;
import es.safareyes.educago.modelo.Evento;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface IEventoRepository extends JpaRepository<Evento, Long>, JpaSpecificationExecutor<Evento> {

    List<Evento> findByEstadoAndInicioBetweenOrderByInicioAsc(
            EstadoEvento estado, LocalDateTime desde, LocalDateTime hasta);

    List<Evento> findByTituloContainingIgnoreCase(String titulo);

    @EntityGraph(attributePaths = {"lugar", "categoria", "organizador", "cursos"})
    Optional<Evento> findWithDetalleById(Long id);

    @Query("""
            SELECT COUNT(e) > 0 FROM Evento e
            WHERE e.lugar.id = :lugarId
              AND e.estado <> es.safareyes.educago.modelo.EstadoEvento.CANCELADO
              AND e.inicio < :fin
              AND e.fin > :inicio
            """)
    boolean existeSolapamientoLugar(
            @Param("lugarId") Long lugarId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
            SELECT COUNT(e) > 0 FROM Evento e
            WHERE e.lugar.id = :lugarId
              AND e.id <> :eventoId
              AND e.estado <> es.safareyes.educago.modelo.EstadoEvento.CANCELADO
              AND e.inicio < :fin
              AND e.fin > :inicio
            """)
    boolean existeSolapamientoLugarExcluyendo(
            @Param("lugarId") Long lugarId,
            @Param("eventoId") Long eventoId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    @Query(value = """
            SELECT CAST(DATE_TRUNC('day', e.inicio) AS DATE) AS dia,
                   e.id AS id,
                   e.titulo AS titulo,
                   e.inicio AS inicio,
                   e.fin AS fin,
                   c.nombre AS categoriaNombre,
                   c.icono AS icono,
                   c.color AS color
            FROM eventos e
            JOIN categorias c ON e.categoria_id = c.id
            WHERE e.estado IN ('PUBLICADO', 'FINALIZADO')
              AND EXTRACT(YEAR FROM e.inicio) = :anio
              AND EXTRACT(MONTH FROM e.inicio) = :mes
            ORDER BY e.inicio ASC
            """, nativeQuery = true)
    List<EventoCalendarioView> obtenerCalendarioMes(@Param("anio") int anio, @Param("mes") int mes);

    @Modifying(clearAutomatically = true)
    @Query("""
            UPDATE Evento e
            SET e.estado = es.safareyes.educago.modelo.EstadoEvento.FINALIZADO
            WHERE e.estado = es.safareyes.educago.modelo.EstadoEvento.PUBLICADO
              AND e.fin < :ahora
            """)
    int finalizarEventosVencidos(@Param("ahora") LocalDateTime ahora);
}