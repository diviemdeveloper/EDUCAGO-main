package es.safareyes.educago.service.impl;

import es.safareyes.educago.dto.request.PublicacionRequest;
import es.safareyes.educago.dto.response.PublicacionResponse;
import es.safareyes.educago.exception.AccesoDenegadoException;
import es.safareyes.educago.exception.RecursoNoEncontradoException;
import es.safareyes.educago.exception.ReglaNegocioException;
import es.safareyes.educago.mapper.IPublicacionMapper;
import es.safareyes.educago.modelo.*;
import es.safareyes.educago.repositorios.IEventoRepository;
import es.safareyes.educago.repositorios.IInscripcionRepository;
import es.safareyes.educago.repositorios.IPublicacionRepository;
import es.safareyes.educago.repositorios.IUsuarioRepository;
import es.safareyes.educago.service.INotificacionService;
import es.safareyes.educago.service.IPublicacionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublicacionServiceImpl implements IPublicacionService {

    private final IPublicacionRepository publicacionRepository;
    private final IEventoRepository eventoRepository;
    private final IUsuarioRepository usuarioRepository;
    private final IInscripcionRepository inscripcionRepository;
    private final INotificacionService notificacionService;
    private final IPublicacionMapper publicacionMapper;

    @Override
    @Transactional
    public PublicacionResponse crearPublicacion(Long eventoId, PublicacionRequest request, String email) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el evento con id " + eventoId));

        Usuario autor = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        // RN-09: Solo eventos FINALIZADO
        if (evento.getEstado() != EstadoEvento.FINALIZADO) {
            throw new ReglaNegocioException("Solo se pueden publicar resultados en eventos FINALIZADO");
        }

        // RN-09: Solo el organizador o un estudiante con asistencia confirmada
        boolean esOrganizador = evento.getOrganizador().getId().equals(autor.getId());
        boolean esAsistenteConfirmado = inscripcionRepository.findByUsuarioIdAndEventoId(autor.getId(), eventoId)
                .map(i -> Boolean.TRUE.equals(i.getAsistio()))
                .orElse(false);

        if (!esOrganizador && !esAsistenteConfirmado) {
            throw new AccesoDenegadoException("Solo el organizador o asistentes confirmados pueden publicar resultados");
        }

        Publicacion publicacion = Publicacion.builder()
                .texto(request.contenido())
                .evento(evento)
                .autor(autor)
                .build();

        Publicacion guardada = publicacionRepository.save(publicacion);

        // Notificar a quienes siguen o están inscritos en el evento (7.9)
        inscripcionRepository.findByEventoId(eventoId).stream()
                .map(Inscripcion::getUsuario)
                .filter(u -> !u.getId().equals(autor.getId()))
                .distinct()
                .forEach(seguidor -> notificacionService.crearNotificacion(
                        seguidor,
                        TipoNotificacion.NUEVA_PUBLICACION,
                        "Nuevos resultados publicados en el evento: " + evento.getTitulo(),
                        "EVENTO",
                        evento.getId()
                ));

        return publicacionMapper.toResponse(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PublicacionResponse> listarPorEvento(Long eventoId) {
        if (!eventoRepository.existsById(eventoId)) {
            throw new RecursoNoEncontradoException("No existe el evento con id " + eventoId);
        }
        return publicacionRepository.findByEventoIdOrderByCreadaEnDesc(eventoId)
                .stream()
                .map(publicacionMapper::toResponse)
                .toList();
    }
}