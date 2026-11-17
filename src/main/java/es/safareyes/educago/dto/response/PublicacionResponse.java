package es.safareyes.educago.dto.response;

import java.time.LocalDateTime;

public record PublicacionResponse(
        Long id,
        String contenido,
        Long eventoId,
        Long autorId,
        String autorNombre,
        LocalDateTime creadaEn
) {}