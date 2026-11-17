package es.safareyes.educago.dto.response;

import es.safareyes.educago.modelo.EstadoInscripcion;
import es.safareyes.educago.modelo.TipoInscripcion;

import java.time.LocalDateTime;

public record InscripcionResponse(
        Long id,
        Long eventoId,
        String eventoTitulo,
        LocalDateTime eventoInicio,
        Long usuarioId,
        String usuarioNombre,
        TipoInscripcion tipo,
        EstadoInscripcion estado,
        Integer posicionEspera,
        Boolean asistio,
        LocalDateTime creadaEn
) {}