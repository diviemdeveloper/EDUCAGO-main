package es.safareyes.educago.repositorios;

import es.safareyes.educago.modelo.FotoPublicacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IFotoPublicacionRepository extends JpaRepository<FotoPublicacion, Long> {
    long countByPublicacionId(Long publicacionId);
}