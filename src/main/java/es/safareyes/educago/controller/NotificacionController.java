package es.safareyes.educago.controller;

import es.safareyes.educago.dto.response.NotificacionResponse;
import es.safareyes.educago.service.INotificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notificaciones")
@RequiredArgsConstructor
@Tag(name = "Notificaciones", description = "Consulta y gestión de notificaciones del usuario")
public class NotificacionController {

    private final INotificacionService notificacionService;

    @GetMapping
    @Operation(summary = "Listar notificaciones del usuario autenticado")
    public ResponseEntity<Page<NotificacionResponse>> listarMisNotificaciones(
            @RequestParam(required = false) Boolean leida,
            @PageableDefault(size = 20) Pageable pageable,
            Authentication auth) {

        boolean soloNoLeidas = Boolean.FALSE.equals(leida);
        return ResponseEntity.ok(
                notificacionService.listarMisNotificaciones(auth.getName(), soloNoLeidas, pageable)
        );
    }

    @PatchMapping("/{id}/leer")
    @Operation(summary = "Marcar una notificación como leída")
    public ResponseEntity<NotificacionResponse> marcarComoLeida(
            @PathVariable Long id,
            Authentication auth) {

        return ResponseEntity.ok(notificacionService.marcarComoLeida(id, auth.getName()));
    }
}