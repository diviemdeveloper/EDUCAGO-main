package es.safareyes.educago.service;

import es.safareyes.educago.dto.response.NotificacionResponse;
import es.safareyes.educago.modelo.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface INotificacionService {

    List<NotificacionResponse> obtenerMisNotificaciones(Usuario usuario);

    Page<NotificacionResponse> obtenerMisNotificacionesPaginadas(Usuario usuario, Pageable pageable);

    void marcarComoLeida(Long id, Usuario usuario);

    int marcarTodasComoLeidas(Usuario usuario);

    // Tareas programadas (RN-02 y RN-07)
    void enviarRecordatorios24Horas();

    void enviarRecordatorios1Hora();

    int finalizarEventosTerminados();
}