package es.safareyes.educago.dto.response;

import es.safareyes.educago.modelo.EstadoEvento;

import java.time.LocalDateTime;
import java.util.List;

public record EventoResponse(
        Long id,
        String titulo,
        String descripcion,
        String requisitos,
        LocalDateTime inicio,
        LocalDateTime fin,
        EstadoEvento estado,
        Integer aforoMaximo,
        Integer plazasLibres,
        LocalDateTime fechaLimiteInscripcion,
        Long lugarId,
        String lugarNombre,
        Long categoriaId,
        String categoriaNombre,
        String categoriaIcono,
        String categoriaColor,
        Long organizadorId,
        String organizadorNombre,
        List<String> cursos
) {}