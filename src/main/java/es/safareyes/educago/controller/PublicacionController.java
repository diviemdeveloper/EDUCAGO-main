package es.safareyes.educago.controller;

import es.safareyes.educago.dto.request.PublicacionRequest;
import es.safareyes.educago.dto.response.PublicacionResponse;
import es.safareyes.educago.service.IPublicacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/eventos/{eventoId}/publicaciones")
@RequiredArgsConstructor
@Tag(name = "Publicaciones", description = "Resultados y crónicas tras finalizar un evento")
public class PublicacionController {

    private final IPublicacionService publicacionService;

    @PostMapping
    @Operation(summary = "Publicar resultados de un evento finalizado")
    public ResponseEntity<PublicacionResponse> crearPublicacion(
            @PathVariable Long eventoId,
            @Valid @RequestBody PublicacionRequest request,
            Authentication auth) {
        PublicacionResponse creada = publicacionService.crearPublicacion(eventoId, request, auth.getName());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();
        return ResponseEntity.created(location).body(creada);
    }

    @GetMapping
    @Operation(summary = "Listar publicaciones y fotos de un evento")
    public ResponseEntity<List<PublicacionResponse>> listarPublicaciones(@PathVariable Long eventoId) {
        return ResponseEntity.ok(publicacionService.listarPorEvento(eventoId));
    }
}