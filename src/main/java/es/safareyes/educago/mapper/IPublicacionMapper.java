package es.safareyes.educago.mapper;

import es.safareyes.educago.dto.response.PublicacionResponse;
import es.safareyes.educago.modelo.Publicacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface IPublicacionMapper {

    @Mapping(target = "contenido", source = "texto")
    @Mapping(target = "eventoId", source = "evento.id")
    @Mapping(target = "autorId", source = "autor.id")
    @Mapping(target = "autorNombre", source = "autor.nombre")
    PublicacionResponse toResponse(Publicacion publicacion);
}