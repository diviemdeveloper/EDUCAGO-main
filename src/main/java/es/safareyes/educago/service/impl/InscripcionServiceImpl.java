package es.safareyes.educago.service.impl;

import es.safareyes.educago.dto.request.CrearInscripcionRequest;
import es.safareyes.educago.dto.request.MarcarAsistenciaRequest;
import es.safareyes.educago.dto.response.InscripcionResponse;
import es.safareyes.educago.exception.AccesoDenegadoException;
import es.safareyes.educago.exception.ConflictoException;
import es.safareyes.educago.exception.RecursoNoEncontradoException;
import es.safareyes.educago.exception.ReglaNegocioException;
import es.safareyes.educago.mapper.IInscripcionMapper;
import es.safareyes.educago.modelo.*;
import es.safareyes.educago.repositorios.*;
import es.safareyes.educago.service.IInscripcionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InscripcionServiceImpl implements IInscripcionService {

    private final IInscripcionRepository inscripcionRepository;
    private final IEventoRepository eventoRepository;
    private final INotificacionRepository notificacionRepository;
    private final IInscripcionMapper inscripcionMapper;

    @Override
    @Transactional
    public InscripcionResponse inscribir(Long eventoId, CrearInscripcionRequest request, Usuario usuario) {
        Evento evento = eventoRepository.findByIdConRelaciones(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado con ID: " + eventoId));

        if (evento.getEstado() != EstadoEvento.PUBLICADO) {
            throw new ReglaNegocioException("Solo es posible inscribirse en eventos en estado PUBLICADO.");
        }

        if (LocalDateTime.now().isAfter(evento.getFechaLimiteInscripcion())) {
            throw new ReglaNegocioException("El plazo de inscripción para este evento ha finalizado.");
        }

        // RN-03: Restricción por curso (comparando por ID)
        if (evento.getCursos() != null && !evento.getCursos().isEmpty()) {
            Long cursoUsuarioId = (usuario.getCurso() != null) ? usuario.getCurso().getId() : null;
            boolean autorizado = cursoUsuarioId != null && evento.getCursos().stream()
                    .anyMatch(c -> c.getId().equals(cursoUsuarioId));
            if (!autorizado) {
                throw new ReglaNegocioException("No perteneces a ninguno de los cursos autorizados para este evento.");
            }
        }

        if (inscripcionRepository.existsByEventoIdAndUsuarioId(eventoId, usuario.getId())) {
            throw new ConflictoException("Ya te encuentras inscrito en este evento.");
        }

        EstadoInscripcion estadoFinal = null;
        Integer posicionEspera = null;

        if (request.tipo() == TipoInscripcion.ASISTIRE) {
            // RN-04: Solapamiento de horarios con otros eventos con plaza confirmada
            long solapamientos = inscripcionRepository.countSolapamientosAsistenciaUsuario(
                    usuario.getId(), evento.getInicio(), evento.getFin()
            );
            if (solapamientos > 0) {
                throw new ConflictoException("Ya tienes asistencia confirmada a otro evento programado en el mismo horario.");
            }

            // RN-05: Aforo máximo y lista de espera
            long ocupadas = inscripcionRepository.countByEventoIdAndTipoAndEstado(
                    eventoId, TipoInscripcion.ASISTIRE, EstadoInscripcion.CON_PLAZA
            );

            if (ocupadas >= evento.getAforoMaximo()) {
                estadoFinal = EstadoInscripcion.EN_ESPERA;
                long enEspera = inscripcionRepository.countByEventoIdAndTipoAndEstado(
                        eventoId, TipoInscripcion.ASISTIRE, EstadoInscripcion.EN_ESPERA
                );
                posicionEspera = (int) enEspera + 1;
            } else {
                estadoFinal = EstadoInscripcion.CON_PLAZA;
            }
        }

        Inscripcion inscripcion = Inscripcion.builder()
                .evento(evento)
                .usuario(usuario)
                .tipo(request.tipo())
                .estado(estadoFinal)
                .posicionEspera(posicionEspera)
                .asistio(false)
                .build();

        Inscripcion guardada = inscripcionRepository.save(inscripcion);
        return inscripcionMapper.toResponse(guardada);
    }

    @Override
    @Transactional
    public void cancelarInscripcion(Long eventoId, Usuario usuario) {
        Inscripcion inscripcion = inscripcionRepository.findByEventoIdAndUsuarioId(eventoId, usuario.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No tienes ninguna inscripción activa en este evento."));

        boolean teniaPlaza = (inscripcion.getTipo() == TipoInscripcion.ASISTIRE
                && inscripcion.getEstado() == EstadoInscripcion.CON_PLAZA);

        inscripcionRepository.delete(inscripcion);

        // RN-05: Si liberó plaza, promocionar al primero en lista de espera
        if (teniaPlaza) {
            promocionarSiguienteListaEspera(eventoId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionResponse> obtenerInscripcionesEvento(Long eventoId, Usuario usuario) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado con ID: " + eventoId));

        validarOrganizadorOAdmin(evento, usuario);

        return inscripcionRepository.findByEventoId(eventoId).stream()
                .map(inscripcionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public InscripcionResponse marcarAsistencia(Long eventoId, Long inscripcionId, MarcarAsistenciaRequest request, Usuario organizador) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado con ID: " + eventoId));

        validarOrganizadorOAdmin(evento, organizador);

        // RN-06: Solo se puede pasar lista cuando el evento ha FINALIZADO
        if (evento.getEstado() != EstadoEvento.FINALIZADO) {
            throw new ReglaNegocioException("Solo se puede confirmar asistencia cuando el evento está FINALIZADO.");
        }

        Inscripcion inscripcion = inscripcionRepository.findById(inscripcionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Inscripción no encontrada con ID: " + inscripcionId));

        if (!inscripcion.getEvento().getId().equals(eventoId)) {
            throw new ReglaNegocioException("La inscripción no pertenece al evento indicado.");
        }

        if (inscripcion.getTipo() != TipoInscripcion.ASISTIRE || inscripcion.getEstado() != EstadoInscripcion.CON_PLAZA) {
            throw new ReglaNegocioException("Solo se puede marcar asistencia a inscritos con plaza confirmada (CON_PLAZA).");
        }

        inscripcion.setAsistio(request.asistio());
        return inscripcionMapper.toResponse(inscripcionRepository.save(inscripcion));
    }

    private void promocionarSiguienteListaEspera(Long eventoId) {
        Optional<Inscripcion> primeroEnEspera = inscripcionRepository
                .findTopByEventoIdAndTipoAndEstadoOrderByPosicionEsperaAsc(
                        eventoId, TipoInscripcion.ASISTIRE, EstadoInscripcion.EN_ESPERA
                );

        if (primeroEnEspera.isPresent()) {
            Inscripcion promovido = primeroEnEspera.get();
            promovido.setEstado(EstadoInscripcion.CON_PLAZA);
            promovido.setPosicionEspera(null);
            inscripcionRepository.save(promovido);

            inscripcionRepository.decrementarPosicionesListaEspera(eventoId);

            Notificacion notificacion = Notificacion.builder()
                    .usuario(promovido.getUsuario())
                    .tipo(TipoNotificacion.LISTA_ESPERA)
                    .mensaje("¡Has obtenido plaza confirmada para el evento: " + promovido.getEvento().getTitulo() + "!")
                    .recurso("EVENTO")
                    .recursoId(eventoId)
                    .leida(false)
                    .build();
            notificacionRepository.save(notificacion);
        }
    }

    private void validarOrganizadorOAdmin(Evento evento, Usuario usuario) {
        if (usuario.getRol() != Rol.ADMIN && !evento.getOrganizador().getId().equals(usuario.getId())) {
            throw new AccesoDenegadoException("No tienes permisos para gestionar inscripciones en este evento.");
        }
    }
}