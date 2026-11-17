package es.safareyes.educago.repositorios;

import es.safareyes.educago.modelo.Curso;
import es.safareyes.educago.modelo.EstadoEvento;
import es.safareyes.educago.modelo.Evento;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class EventoSpecification {

    private EventoSpecification() {}

    public static Specification<Evento> filtrar(
            Long categoriaId,
            Long cursoId,
            String texto,
            LocalDateTime desde,
            LocalDateTime hasta,
            boolean incluirBorradoresYCancelados) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (!incluirBorradoresYCancelados) {
                predicates.add(root.get("estado").in(EstadoEvento.PUBLICADO, EstadoEvento.FINALIZADO));
            }

            if (categoriaId != null) {
                predicates.add(cb.equal(root.get("categoria").get("id"), categoriaId));
            }

            if (cursoId != null) {
                query.distinct(true);
                Join<Evento, Curso> cursosJoin = root.join("cursos", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.isNull(cursosJoin.get("id")),
                        cb.equal(cursosJoin.get("id"), cursoId)
                ));
            }

            if (texto != null && !texto.isBlank()) {
                String patron = "%" + texto.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("titulo")), patron),
                        cb.like(cb.lower(root.get("descripcion")), patron)
                ));
            }

            if (desde != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("inicio"), desde));
            }

            if (hasta != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("inicio"), hasta));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}