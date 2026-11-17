package es.safareyes.educago.dto.response;

import java.time.LocalDateTime;

public record FotoResponse(
        Long id,
        String nombreOriginal,
        String tipoMime,
        Long tamano,
        Integer orden,
        String url,
        LocalDateTime subidaEn
) {}