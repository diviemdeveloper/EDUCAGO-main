package es.safareyes.educago.repositorios;

import es.safareyes.educago.modelo.Publicacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IPublicacionRepository extends JpaRepository<Publicacion, Long> {

    @EntityGraph(attributePaths = {"autor"})
    List<Publicacion> findByEventoIdOrderByCreadaEnDesc(Long eventoId);
}