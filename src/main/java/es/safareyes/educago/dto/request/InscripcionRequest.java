package es.safareyes.educago.dto.request;

import es.safareyes.educago.modelo.TipoInscripcion;
import jakarta.validation.constraints.NotNull;

public record InscripcionRequest(
        @NotNull(message = "El tipo de inscripción es obligatorio")
        TipoInscripcion tipo
) {}