package es.safareyes.educago.mapper;

import es.safareyes.educago.dto.response.NotificacionResponse;
import es.safareyes.educago.modelo.Notificacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface INotificacionMapper {

    @Mapping(target = "tipo", expression = "java(notificacion.getTipo().name())")
    NotificacionResponse toResponse(Notificacion notificacion);
}