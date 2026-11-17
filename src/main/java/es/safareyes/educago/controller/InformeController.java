package es.safareyes.educago.controller;

import es.safareyes.educago.dto.response.ParticipacionDto;
import es.safareyes.educago.repositorios.IInscripcionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/informes")
@RequiredArgsConstructor
@Tag(name = "Informes", description = "Informes de participación para dirección")
public class InformeController {

    private final IInscripcionRepository inscripcionRepository;

    @GetMapping("/participacion")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Participación confirmada por categoría y curso en eventos finalizados")
    public ResponseEntity<List<ParticipacionDto>> participacion(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(
                inscripcionRepository.obtenerInformeParticipacion(desde.atStartOfDay(), hasta.atTime(LocalTime.MAX))
        );
    }
}