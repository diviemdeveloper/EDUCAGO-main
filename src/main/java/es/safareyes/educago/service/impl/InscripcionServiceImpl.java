package es.safareyes.educago.service.impl;

import es.safareyes.educago.dto.request.InscripcionRequest;
import es.safareyes.educago.dto.response.InscripcionResponse;
import es.safareyes.educago.exception.AccesoDenegadoException;
import es.safareyes.educago.exception.ConflictoException;
import es.safareyes.educago.exception.RecursoNoEncontradoException;
import es.safareyes.educago.exception.ReglaNegocioException;
import es.safareyes.educago.mapper.IInscripcionMapper;
import es.safareyes.educago.modelo.*;
import es.safareyes.educago.repositorios.IEventoRepository;
import es.safareyes.educago.repositorios.IInscripcionRepository;
import es.safareyes.educago.repositorios.IUsuarioRepository;
import es.safareyes.educago.service.IInscripcionService;
import es.safareyes.educago.service.INotificacionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class InscripcionServiceImpl implements IInscripcionService {

    private final IInscripcionRepository inscripcionRepository;
    private final IEventoRepository eventoRepository;
    private final IUsuarioRepository usuarioRepository;
    private final INotificacionService notificacionService;
    private final IInscripcionMapper inscripcionMapper;

    @Override
    @Transactional
    public InscripcionResponse inscribirse(Long eventoId, InscripcionRequest request, String email) {
        Usuario estudiante = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el evento con id " + eventoId));

        // RN-03: Restricción por curso -> 403 Forbidden
        if (evento.getCursos() != null && !evento.getCursos().isEmpty()) {
            boolean pertenece = estudiante.getCurso() != null &&
                    evento.getCursos().stream().anyMatch(c -> c.getId().equals(estudiante.getCurso().getId()));
            if (!pertenece) {
                throw new AccesoDenegadoException("Este evento está restringido a otros cursos");
            }
        }

        // RN-04: Solo eventos PUBLICADO y dentro de fecha límite -> 422
        if (evento.getEstado() != EstadoEvento.PUBLICADO) {
            throw new ReglaNegocioException("Solo es posible inscribirse en eventos publicados");
        }
        if (evento.getFechaLimiteInscripcion() != null && LocalDateTime.now().isAfter(evento.getFechaLimiteInscripcion())) {
            throw new ReglaNegocioException("Ha finalizado el plazo de inscripción para este evento");
        }

        Optional<Inscripcion> existenteOpt = inscripcionRepository.findByUsuarioIdAndEventoId(estudiante.getId(), eventoId);
        if (existenteOpt.isPresent()) {
            Inscripcion existente = existenteOpt.get();
            if (existente.getTipo() == request.tipo()) {
                throw new ConflictoException("Ya estás inscrito en este evento con modalidad " + request.tipo());
            }
            if (existente.getTipo() == TipoInscripcion.ASISTIRE && request.tipo() == TipoInscripcion.ME_INTERESA) {
                throw new ReglaNegocioException("Para liberar tu plaza debes cancelar tu inscripción");
            }
            // Cambio de ME_INTERESA -> ASISTIRE actualiza la existente (RN-04)
            existente.setTipo(TipoInscripcion.ASISTIRE);
            asignarPlazaOListaEspera(existente, evento);
            return inscripcionMapper.toResponse(inscripcionRepository.save(existente));
        }

        Inscripcion nueva = Inscripcion.builder()
                .usuario(estudiante)
                .evento(evento)
                .tipo(request.tipo())
                .asistio(false)
                .build();

        if (request.tipo() == TipoInscripcion.ME_INTERESA) {
            nueva.setEstado(EstadoInscripcion.INTERESADO);
            nueva.setPosicionEspera(null);
        } else {
            asignarPlazaOListaEspera(nueva, evento);
        }

        Inscripcion guardada = inscripcionRepository.save(nueva);
        log.info("Inscripción creada: usuario={}, evento={}, tipo={}, estado={}",
                email, eventoId, guardada.getTipo(), guardada.getEstado());
        return inscripcionMapper.toResponse(guardada);
    }

    private void asignarPlazaOListaEspera(Inscripcion inscripcion, Evento evento) {
        long plazasOcupadas = inscripcionRepository.countByEventoIdAndEstado(evento.getId(), EstadoInscripcion.CON_PLAZA);
        if (plazasOcupadas < evento.getAforoMaximo()) {
            inscripcion.setEstado(EstadoInscripcion.CON_PLAZA);
            inscripcion.setPosicionEspera(null);
        } else {
            long enEspera = inscripcionRepository.countByEventoIdAndEstado(evento.getId(), EstadoInscripcion.EN_ESPERA);
            inscripcion.setEstado(EstadoInscripcion.EN_ESPERA);
            inscripcion.setPosicionEspera((int) enEspera + 1);
        }
    }

    @Override
    @Transactional
    public void cancelarInscripcion(Long eventoId, String email) {
        Usuario estudiante = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        Inscripcion inscripcion = inscripcionRepository.findByUsuarioIdAndEventoId(estudiante.getId(), eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No tienes inscripción en este evento"));

        boolean liberabaPlaza = inscripcion.getEstado() == EstadoInscripcion.CON_PLAZA;
        Evento evento = inscripcion.getEvento();
        inscripcionRepository.delete(inscripcion);

        // RN-05: Promoción automática del primero en espera
        if (liberabaPlaza) {
            inscripcionRepository.findFirstByEventoIdAndEstadoOrderByCreadaEnAsc(eventoId, EstadoInscripcion.EN_ESPERA)
                    .ifPresent(siguiente -> {
                        siguiente.setEstado(EstadoInscripcion.CON_PLAZA);
                        siguiente.setPosicionEspera(null);
                        inscripcionRepository.save(siguiente);

                        reordenarListaEspera(eventoId);

                        notificacionService.crearNotificacion(
                                siguiente.getUsuario(),
                                TipoNotificacion.LISTA_ESPERA,
                                "¡Has obtenido plaza confirmada para el evento: " + evento.getTitulo() + "!",
                                "EVENTO",
                                evento.getId()
                        );
                    });
        } else {
            reordenarListaEspera(eventoId);
        }
    }

    private void reordenarListaEspera(Long eventoId) {
        List<Inscripcion> cola = inscripcionRepository.findByEventoIdAndEstadoOrderByCreadaEnAsc(
                eventoId, EstadoInscripcion.EN_ESPERA);
        for (int i = 0; i < cola.size(); i++) {
            cola.get(i).setPosicionEspera(i + 1);
        }
        inscripcionRepository.saveAll(cola);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionResponse> listarMiAgenda(String email, TipoInscripcion tipo) {
        List<Inscripcion> lista = (tipo != null)
                ? inscripcionRepository.findByUsuarioEmailAndTipoOrderByEventoInicioAsc(email, tipo)
                : inscripcionRepository.findByUsuarioEmailOrderByEventoInicioAsc(email);
        return lista.stream().map(inscripcionMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InscripcionResponse> listarInscritos(Long eventoId, String email, Pageable pageable) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el evento con id " + eventoId));

        Usuario solicitante = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        if (solicitante.getRol() != Rol.ADMIN && !evento.getOrganizador().getId().equals(solicitante.getId())) {
            throw new AccesoDenegadoException("Solo el organizador del evento o un administrador pueden ver los inscritos");
        }

        return inscripcionRepository.findByEventoId(eventoId, pageable).map(inscripcionMapper::toResponse);
    }

    @Override
    @Transactional
    public InscripcionResponse marcarAsistencia(Long eventoId, Long inscripcionId, Boolean asistio, String email) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el evento con id " + eventoId));

        Usuario solicitante = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        // RN-08: Solo organizador propio o ADMIN
        if (solicitante.getRol() != Rol.ADMIN && !evento.getOrganizador().getId().equals(solicitante.getId())) {
            throw new AccesoDenegadoException("No tienes permiso para pasar lista en este evento");
        }

        if (evento.getEstado() != EstadoEvento.FINALIZADO) {
            throw new ReglaNegocioException("Solo se puede pasar lista cuando el evento está FINALIZADO");
        }

        Inscripcion inscripcion = inscripcionRepository.findById(inscripcionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la inscripción con id " + inscripcionId));

        if (!inscripcion.getEvento().getId().equals(eventoId)) {
            throw new ReglaNegocioException("La inscripción no pertenece a este evento");
        }

        if (inscripcion.getEstado() != EstadoInscripcion.CON_PLAZA) {
            throw new ReglaNegocioException("Solo se puede registrar asistencia a inscritos con plaza confirmada");
        }

        inscripcion.setAsistio(Boolean.TRUE.equals(asistio));
        return inscripcionMapper.toResponse(inscripcionRepository.save(inscripcion));
    }
}