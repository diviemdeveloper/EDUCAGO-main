package es.safareyes.educago.mapper;

import es.safareyes.educago.dto.request.EventoRequest;
import es.safareyes.educago.dto.response.EventoResponse;
import es.safareyes.educago.modelo.Curso;
import es.safareyes.educago.modelo.Evento;
import org.mapstruct.*;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface IEventoMapper {

    @Mapping(target = "lugarId", source = "lugar.id")
    @Mapping(target = "lugarNombre", source = "lugar.nombre")
    @Mapping(target = "categoriaId", source = "categoria.id")
    @Mapping(target = "categoriaNombre", source = "categoria.nombre")
    @Mapping(target = "categoriaIcono", source = "categoria.icono")
    @Mapping(target = "categoriaColor", source = "categoria.color")
    @Mapping(target = "organizadorId", source = "organizador.id")
    @Mapping(target = "organizadorNombre", source = "organizador.nombre")
    @Mapping(target = "cursos", expression = "java(mapCursos(evento.getCursos()))")
    @Mapping(target = "plazasLibres", ignore = true)
    EventoResponse toBaseResponse(Evento evento);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "lugar", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "organizador", ignore = true)
    @Mapping(target = "cursos", ignore = true)
    @Mapping(target = "creadoEn", ignore = true)
    @Mapping(target = "actualizadoEn", ignore = true)
    Evento toEntity(EventoRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "lugar", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "organizador", ignore = true)
    @Mapping(target = "cursos", ignore = true)
    @Mapping(target = "creadoEn", ignore = true)
    @Mapping(target = "actualizadoEn", ignore = true)
    void updateEntityFromRequest(EventoRequest request, @MappingTarget Evento evento);

    default List<String> mapCursos(Set<Curso> cursos) {
        if (cursos == null || cursos.isEmpty()) {
            return Collections.emptyList();
        }
        return cursos.stream().map(Curso::getNombre).sorted().toList();
    }
}