package es.safareyes.educago.controller;

import es.safareyes.educago.modelo.Categoria;
import es.safareyes.educago.modelo.Lugar;
import es.safareyes.educago.repositorios.ICategoriaRepository;
import es.safareyes.educago.repositorios.ILugarRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Catálogos", description = "Categorías y lugares disponibles")
public class CatalogoController {

    private final ICategoriaRepository categoriaRepository;
    private final ILugarRepository lugarRepository;

    @GetMapping("/categorias")
    @Operation(summary = "Listar categorías con icono y color")
    public ResponseEntity<List<Categoria>> listarCategorias() {
        return ResponseEntity.ok(categoriaRepository.findAll());
    }

    @GetMapping("/lugares")
    @PreAuthorize("hasAnyRole('ORGANIZADOR', 'ADMIN')")
    @Operation(summary = "Listar lugares y aforos")
    public ResponseEntity<List<Lugar>> listarLugares() {
        return ResponseEntity.ok(lugarRepository.findAll());
    }
}