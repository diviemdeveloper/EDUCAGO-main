package es.safareyes.educago.controller;

import es.safareyes.educago.dto.request.AsistenciaRequest;
import es.safareyes.educago.dto.request.InscripcionRequest;
import es.safareyes.educago.dto.response.InscripcionResponse;
import es.safareyes.educago.modelo.TipoInscripcion;
import es.safareyes.educago.service.IInscripcionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Inscripciones", description = "Gestión de asistencia, lista de espera y agenda")
public class InscripcionController {

    private final IInscripcionService inscripcionService;

    @PostMapping("/eventos/{eventoId}/inscripciones")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    @Operation(summary = "Inscribirse en un evento (ME_INTERESA o ASISTIRE)")
    public ResponseEntity<InscripcionResponse> inscribirse(
            @PathVariable Long eventoId,
            @Valid @RequestBody InscripcionRequest request,
            Authentication auth) {
        InscripcionResponse creada = inscripcionService.inscribirse(eventoId, request, auth.getName());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();
        return ResponseEntity.created(location).body(creada);
    }

    @DeleteMapping("/eventos/{eventoId}/inscripciones/me")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    @Operation(summary = "Cancelar mi inscripción y promocionar lista de espera")
    public ResponseEntity<Void> cancelarMiInscripcion(@PathVariable Long eventoId, Authentication auth) {
        inscripcionService.cancelarInscripcion(eventoId, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/usuarios/me/eventos")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    @Operation(summary = "Consultar mi agenda de eventos")
    public ResponseEntity<List<InscripcionResponse>> miAgenda(
            @RequestParam(required = false) TipoInscripcion tipo,
            Authentication auth) {
        return ResponseEntity.ok(inscripcionService.listarMiAgenda(auth.getName(), tipo));
    }

    @GetMapping("/eventos/{eventoId}/inscripciones")
    @PreAuthorize("hasAnyRole('ORGANIZADOR', 'ADMIN')")
    @Operation(summary = "Listar inscritos paginados y lista de espera")
    public ResponseEntity<Page<InscripcionResponse>> listarInscritos(
            @PathVariable Long eventoId,
            @PageableDefault(size = 10, sort = "creadaEn") Pageable pageable,
            Authentication auth) {
        return ResponseEntity.ok(inscripcionService.listarInscritos(eventoId, auth.getName(), pageable));
    }

    @PatchMapping("/eventos/{eventoId}/inscripciones/{inscripcionId}/asistencia")
    @PreAuthorize("hasAnyRole('ORGANIZADOR', 'ADMIN')")
    @Operation(summary = "Pasar lista en evento finalizado")
    public ResponseEntity<InscripcionResponse> marcarAsistencia(
            @PathVariable Long eventoId,
            @PathVariable Long inscripcionId,
            @Valid @RequestBody AsistenciaRequest request,
            Authentication auth) {
        return ResponseEntity.ok(inscripcionService.marcarAsistencia(eventoId, inscripcionId, request.asistio(), auth.getName()));
    }
}