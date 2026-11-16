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

public class EventoSpecification {

    private EventoSpecification() {
    }

    public static Specification<Evento> filtrarEventosPublicados(
            String categoria,
            Long cursoId,
            String texto,
            LocalDateTime desde,
            LocalDateTime hasta
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // El catálogo público muestra eventos en estado PUBLICADO
            predicates.add(cb.equal(root.get("estado"), EstadoEvento.PUBLICADO));

            if (categoria != null && !categoria.isBlank()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("categoria").get("nombre")),
                        categoria.trim().toLowerCase()
                ));
            }

            if (cursoId != null) {
                Join<Evento, Curso> cursoJoin = root.join("cursos", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.isEmpty(root.get("cursos")),
                        cb.equal(cursoJoin.get("id"), cursoId)
                ));
                if (query != null) {
                    query.distinct(true);
                }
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