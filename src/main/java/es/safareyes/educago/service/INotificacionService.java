package es.safareyes.educago.service;

import es.safareyes.educago.dto.response.NotificacionResponse;
import es.safareyes.educago.modelo.TipoNotificacion;
import es.safareyes.educago.modelo.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface INotificacionService {

    Page<NotificacionResponse> listarMisNotificaciones(String email, boolean soloNoLeidas, Pageable pageable);

    NotificacionResponse marcarComoLeida(Long id, String email);

    void crearNotificacion(Usuario destinatario, TipoNotificacion tipo, String mensaje, String recurso, Long recursoId);
}