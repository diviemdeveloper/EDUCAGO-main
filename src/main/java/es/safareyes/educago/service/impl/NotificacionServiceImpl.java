package es.safareyes.educago.service.impl;

import es.safareyes.educago.dto.response.NotificacionResponse;
import es.safareyes.educago.exception.AccesoDenegadoException;
import es.safareyes.educago.exception.RecursoNoEncontradoException;
import es.safareyes.educago.modelo.*;
import es.safareyes.educago.repositorios.IEventoRepository;
import es.safareyes.educago.repositorios.IInscripcionRepository;
import es.safareyes.educago.repositorios.INotificacionRepository;
import es.safareyes.educago.service.INotificacionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificacionServiceImpl implements INotificacionService {

    private final INotificacionRepository notificacionRepository;
    private final IEventoRepository eventoRepository;
    private final IInscripcionRepository inscripcionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<NotificacionResponse> obtenerMisNotificaciones(Usuario usuario) {
        return notificacionRepository.findByUsuarioIdOrderByCreadaEnDesc(usuario.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificacionResponse> obtenerMisNotificacionesPaginadas(Usuario usuario, Pageable pageable) {
        return notificacionRepository.findByUsuarioIdOrderByCreadaEnDesc(usuario.getId(), pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional
    public void marcarComoLeida(Long id, Usuario usuario) {
        Notificacion notificacion = notificacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Notificación no encontrada con ID: " + id));

        if (!notificacion.getUsuario().getId().equals(usuario.getId())) {
            throw new AccesoDenegadoException("No tienes permiso para modificar esta notificación.");
        }

        notificacion.setLeida(true);
        notificacionRepository.save(notificacion);
    }

    @Override
    @Transactional
    public int marcarTodasComoLeidas(Usuario usuario) {
        return notificacionRepository.marcarTodasComoLeidas(usuario.getId());
    }

    @Override
    @Transactional
    public void enviarRecordatorios24Horas() {
        LocalDateTime ahora = LocalDateTime.now();
        enviarRecordatoriosEnVentana(
                ahora.plusHours(23).plusMinutes(30),
                ahora.plusHours(24).plusMinutes(30),
                TipoNotificacion.RECORDATORIO_24H,
                "Recordatorio: Mañana comienza el evento '"
        );
    }

    @Override
    @Transactional
    public void enviarRecordatorios1Hora() {
        LocalDateTime ahora = LocalDateTime.now();
        enviarRecordatoriosEnVentana(
                ahora.plusMinutes(45),
                ahora.plusHours(1).plusMinutes(15),
                TipoNotificacion.RECORDATORIO_1H,
                "Recordatorio: En 1 hora comienza el evento '"
        );
    }

    @Override
    @Transactional
    public int finalizarEventosTerminados() {
        int cerrados = eventoRepository.finalizarEventosVencidos(LocalDateTime.now());
        if (cerrados > 0) {
            log.info("Scheduler: {} evento(s) pasado(s) automáticamente a FINALIZADO.", cerrados);
        }
        return cerrados;
    }

    private void enviarRecordatoriosEnVentana(LocalDateTime desde, LocalDateTime hasta, TipoNotificacion tipo, String prefijoMensaje) {
        List<Evento> eventosProximos = eventoRepository
                .findByEstadoAndInicioBetweenOrderByInicioAsc(EstadoEvento.PUBLICADO, desde, hasta);

        for (Evento evento : eventosProximos) {
            List<Inscripcion> confirmados = inscripcionRepository
                    .findByEventoIdAndTipoAndEstado(evento.getId(), TipoInscripcion.ASISTIRE, EstadoInscripcion.CON_PLAZA);

            for (Inscripcion inscripcion : confirmados) {
                Long usuarioId = inscripcion.getUsuario().getId();
                boolean yaEnviada = notificacionRepository.existsByUsuarioIdAndRecursoIdAndTipo(
                        usuarioId, evento.getId(), tipo
                );

                if (!yaEnviada) {
                    Notificacion noti = Notificacion.builder()
                            .usuario(inscripcion.getUsuario())
                            .tipo(tipo)
                            .mensaje(prefijoMensaje + evento.getTitulo() + "' a las " + evento.getInicio().toLocalTime() + ".")
                            .recurso("EVENTO")
                            .recursoId(evento.getId())
                            .leida(false)
                            .build();
                    notificacionRepository.save(noti);
                }
            }
        }
    }

    private NotificacionResponse toResponse(Notificacion n) {
        return new NotificacionResponse(
                n.getId(),
                n.getTipo().name(),
                n.getMensaje(),
                n.getRecurso(),
                n.getRecursoId(),
                n.getLeida(),
                n.getCreadaEn()
        );
    }
}