package es.safareyes.educago.dto.request;

import jakarta.validation.constraints.NotNull;

public record AsistenciaRequest(
        @NotNull(message = "El campo asistio es obligatorio")
        Boolean asistio
) {}