package es.safareyes.educago.service.impl;

import es.safareyes.educago.dto.response.NotificacionResponse;
import es.safareyes.educago.exception.AccesoDenegadoException;
import es.safareyes.educago.exception.RecursoNoEncontradoException;
import es.safareyes.educago.mapper.INotificacionMapper;
import es.safareyes.educago.modelo.Notificacion;
import es.safareyes.educago.modelo.TipoNotificacion;
import es.safareyes.educago.modelo.Usuario;
import es.safareyes.educago.repositorios.INotificacionRepository;
import es.safareyes.educago.service.INotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificacionServiceImpl implements INotificacionService {

    private final INotificacionRepository notificacionRepository;
    private final INotificacionMapper notificacionMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<NotificacionResponse> listarMisNotificaciones(String email, boolean soloNoLeidas, Pageable pageable) {
        Page<Notificacion> page = soloNoLeidas
                ? notificacionRepository.findByUsuarioEmailAndLeidaFalseOrderByCreadaEnDesc(email, pageable)
                : notificacionRepository.findByUsuarioEmailOrderByCreadaEnDesc(email, pageable);
        return page.map(notificacionMapper::toResponse);
    }

    @Override
    @Transactional
    public NotificacionResponse marcarComoLeida(Long id, String email) {
        Notificacion notificacion = notificacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la notificación con id " + id));

        if (!notificacion.getUsuario().getEmail().equals(email)) {
            throw new AccesoDenegadoException("No puedes modificar notificaciones de otro usuario");
        }

        notificacion.setLeida(true);
        return notificacionMapper.toResponse(notificacionRepository.save(notificacion));
    }

    @Override
    @Transactional
    public void crearNotificacion(Usuario destinatario, TipoNotificacion tipo, String mensaje, String recurso, Long recursoId) {
        Notificacion notificacion = Notificacion.builder()
                .usuario(destinatario)
                .tipo(tipo)
                .mensaje(mensaje)
                .recurso(recurso)
                .recursoId(recursoId)
                .leida(false)
                .build();
        notificacionRepository.save(notificacion);
    }
}