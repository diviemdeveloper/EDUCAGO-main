package es.safareyes.educago.storage;

import es.safareyes.educago.exception.FicheroNoValidoException;
import es.safareyes.educago.exception.RecursoNoEncontradoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class StorageService {

    private static final Set<String> MIME_PERMITIDOS = Set.of("image/jpeg", "image/png", "image/webp");
    private static final Set<String> EXT_PERMITIDAS = Set.of(".jpg", ".jpeg", ".png", ".webp");

    private final Path rootDir;

    public StorageService(@Value("${app.storage.dir:uploads}") String storageDir) {
        this.rootDir = Paths.get(storageDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.rootDir);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo inicializar el directorio de almacenamiento", e);
        }
    }

    public String guardarImagen(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FicheroNoValidoException("El fichero está vacío");
        }

        String contentType = file.getContentType();
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        String extension = original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";

        if (contentType == null || !MIME_PERMITIDOS.contains(contentType) || !EXT_PERMITIDAS.contains(extension)) {
            throw new FicheroNoValidoException("Solo se permiten imágenes JPEG, PNG o WEBP");
        }

        String claveDisco = UUID.randomUUID() + extension;
        try {
            Path destino = this.rootDir.resolve(claveDisco).normalize();
            Files.copy(file.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return claveDisco;
        } catch (IOException e) {
            throw new IllegalStateException("Error al guardar la imagen en disco", e);
        }
    }

    public Resource cargarComoRecurso(String claveDisco) {
        try {
            Path ruta = this.rootDir.resolve(claveDisco).normalize();
            Resource resource = new UrlResource(ruta.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new RecursoNoEncontradoException("Imagen no encontrada en almacenamiento");
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new RecursoNoEncontradoException("Ruta de imagen inválida");
        }
    }

    public void borrarFichero(String claveDisco) {
        try {
            Path ruta = this.rootDir.resolve(claveDisco).normalize();
            Files.deleteIfExists(ruta);
        } catch (IOException ignored) {
        }
    }
}