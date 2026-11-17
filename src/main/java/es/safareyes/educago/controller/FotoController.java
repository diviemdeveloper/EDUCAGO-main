package es.safareyes.educago.controller;

import es.safareyes.educago.dto.response.FotoResponse;
import es.safareyes.educago.exception.AccesoDenegadoException;
import es.safareyes.educago.exception.RecursoNoEncontradoException;
import es.safareyes.educago.exception.ReglaNegocioException;
import es.safareyes.educago.modelo.FotoPublicacion;
import es.safareyes.educago.modelo.Publicacion;
import es.safareyes.educago.repositorios.IFotoPublicacionRepository;
import es.safareyes.educago.repositorios.IPublicacionRepository;
import es.safareyes.educago.storage.StorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Fotos", description = "Subida y descarga de fotografías de publicaciones")
public class FotoController {

    private final IPublicacionRepository publicacionRepository;
    private final IFotoPublicacionRepository fotoRepository;
    private final StorageService storageService;

    @PostMapping(value = "/publicaciones/{id}/fotos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    @Operation(summary = "Subir foto a una publicación (máximo 10, solo autor)")
    public ResponseEntity<FotoResponse> subirFoto(
            @PathVariable Long id,
            @RequestPart("file") MultipartFile file,
            Authentication auth) {

        Publicacion publicacion = publicacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la publicación con id " + id));

        if (!publicacion.getAutor().getEmail().equals(auth.getName())) {
            throw new AccesoDenegadoException("Solo el autor de la publicación puede subir fotos");
        }

        long actuales = fotoRepository.countByPublicacionId(id);
        if (actuales >= 10) {
            throw new ReglaNegocioException("Una publicación admite como máximo 10 fotografías");
        }

        String claveDisco = storageService.guardarImagen(file);
        FotoPublicacion foto = FotoPublicacion.builder()
                .url("pending")
                .nombreOriginal(file.getOriginalFilename())
                .claveDisco(claveDisco)
                .tipo(file.getContentType())
                .tamano(file.getSize())
                .orden((int) actuales + 1)
                .publicacion(publicacion)
                .build();

        FotoPublicacion guardada = fotoRepository.save(foto);
        String url = "/api/v1/fotos/" + guardada.getId();
        guardada.setUrl(url);
        guardada = fotoRepository.save(guardada);

        FotoResponse response = new FotoResponse(
                guardada.getId(), guardada.getNombreOriginal(), guardada.getTipo(),
                guardada.getTamano(), guardada.getOrden(), url, guardada.getCreadaEn()
        );

        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(url)
                .build()
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/fotos/{id}")
    @Transactional(readOnly = true)
    @Operation(summary = "Descargar fotografía por id")
    public ResponseEntity<Resource> descargarFoto(@PathVariable Long id) {
        FotoPublicacion foto = fotoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la foto con id " + id));

        Resource resource = storageService.cargarComoRecurso(foto.getClaveDisco());
        MediaType mediaType = foto.getTipo() != null
                ? MediaType.parseMediaType(foto.getTipo())
                : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(resource);
    }
}