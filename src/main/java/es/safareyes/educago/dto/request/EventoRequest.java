package es.safareyes.educago.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.Set;

@FechasEventoValidas
public record EventoRequest(
        @NotBlank(message = "El título es obligatorio")
        String titulo,

        @NotBlank(message = "La descripción es obligatoria")
        String descripcion,

        String requisitos,

        @NotNull(message = "La fecha de inicio es obligatoria")
        LocalDateTime inicio,

        @NotNull(message = "La fecha de fin es obligatoria")
        LocalDateTime fin,

        @NotNull(message = "El aforo máximo es obligatorio")
        @Positive(message = "El aforo debe ser mayor que cero")
        Integer aforoMaximo,

        LocalDateTime fechaLimiteInscripcion,

        @NotNull(message = "El lugar es obligatorio")
        Long lugarId,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId,

        Set<Long> cursosIds
) {}