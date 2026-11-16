package es.safareyes.educago.dto.response;

public interface EstadisticaCategoriaProjection {
    Long getCategoriaId();
    String getNombreCategoria();
    Long getTotalEventos();
    Long getTotalInscripcionesConfirmadas();
    Long getTotalAsistenciasReales();
}