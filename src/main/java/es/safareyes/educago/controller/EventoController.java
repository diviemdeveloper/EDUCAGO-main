package es.safareyes.educago.controller;

import es.safareyes.educago.dto.request.CambiarEstadoEventoRequest;
import es.safareyes.educago.dto.request.EventoRequest;
import es.safareyes.educago.dto.response.EventoCalendarioView;
import es.safareyes.educago.dto.response.EventoResponse;
import es.safareyes.educago.service.IEventoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/eventos")
@RequiredArgsConstructor
@Tag(name = "Eventos", description = "Gestión, búsqueda y calendario de eventos escolares")
public class EventoController {

    private final IEventoService eventoService;

    @GetMapping
    @Operation(summary = "Listado paginado de eventos con filtros combinables")
    public ResponseEntity<Page<EventoResponse>> listarEventos(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long cursoId,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @PageableDefault(size = 10, sort = "inicio", direction = Sort.Direction.ASC) Pageable pageable,
            Authentication auth) {
        return ResponseEntity.ok(
                eventoService.listarEventos(categoriaId, cursoId, texto, desde, hasta, esGestor(auth), pageable)
        );
    }

    @GetMapping("/calendario")
    @Operation(summary = "Eventos del mes agrupados por día con icono y color")
    public ResponseEntity<Map<LocalDate, List<EventoCalendarioView>>> calendario(
            @RequestParam int mes,
            @RequestParam int anio) {
        return ResponseEntity.ok(eventoService.obtenerCalendario(mes, anio));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un evento con plazas libres y cursos")
    public ResponseEntity<EventoResponse> detalle(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(eventoService.obtenerPorId(id, esGestor(auth)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ORGANIZADOR', 'ADMIN')")
    @Operation(summary = "Crear evento en estado BORRADOR")
    public ResponseEntity<EventoResponse> crear(@Valid @RequestBody EventoRequest request, Authentication auth) {
        EventoResponse creado = eventoService.crearEvento(request, auth.getName());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ORGANIZADOR', 'ADMIN')")
    @Operation(summary = "Editar evento existente")
    public ResponseEntity<EventoResponse> editar(
            @PathVariable Long id,
            @Valid @RequestBody EventoRequest request,
            Authentication auth) {
        return ResponseEntity.ok(eventoService.editarEvento(id, request, auth.getName()));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ORGANIZADOR', 'ADMIN')")
    @Operation(summary = "Cambiar estado del evento (PUBLICADO, FINALIZADO, CANCELADO)")
    public ResponseEntity<EventoResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody CambiarEstadoEventoRequest request,
            Authentication auth) {
        return ResponseEntity.ok(eventoService.cambiarEstado(id, request.estado(), auth.getName()));
    }

    private boolean esGestor(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ORGANIZADOR") || a.getAuthority().equals("ROLE_ADMIN"));
    }
}