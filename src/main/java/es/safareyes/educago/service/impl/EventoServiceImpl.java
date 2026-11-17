package es.safareyes.educago.service.impl;

import es.safareyes.educago.dto.request.EventoRequest;
import es.safareyes.educago.dto.response.EventoCalendarioView;
import es.safareyes.educago.dto.response.EventoResponse;
import es.safareyes.educago.exception.AccesoDenegadoException;
import es.safareyes.educago.exception.ConflictoException;
import es.safareyes.educago.exception.RecursoNoEncontradoException;
import es.safareyes.educago.exception.ReglaNegocioException;
import es.safareyes.educago.mapper.IEventoMapper;
import es.safareyes.educago.modelo.*;
import es.safareyes.educago.repositorios.*;
import es.safareyes.educago.service.IEventoService;
import es.safareyes.educago.service.INotificacionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventoServiceImpl implements IEventoService {

    private final IEventoRepository eventoRepository;
    private final ILugarRepository lugarRepository;
    private final ICategoriaRepository categoriaRepository;
    private final ICursoRepository cursoRepository;
    private final IUsuarioRepository usuarioRepository;
    private final IInscripcionRepository inscripcionRepository;
    private final ICambioEventoRepository cambioEventoRepository;
    private final INotificacionRepository notificacionRepository;
    private final INotificacionService notificacionService;
    private final IEventoMapper eventoMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<EventoResponse> listarEventos(
            Long categoriaId, Long cursoId, String texto,
            LocalDateTime desde, LocalDateTime hasta,
            boolean esGestor, Pageable pageable) {
        return eventoRepository
                .findAll(EventoSpecification.filtrar(categoriaId, cursoId, texto, desde, hasta, esGestor), pageable)
                .map(this::enriquecerConPlazas);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<LocalDate, List<EventoCalendarioView>> obtenerCalendario(int mes, int anio) {
        return eventoRepository.obtenerCalendarioMes(anio, mes).stream()
                .collect(Collectors.groupingBy(
                        EventoCalendarioView::getDia,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public EventoResponse obtenerPorId(Long id, boolean esGestor) {
        Evento evento = eventoRepository.findWithDetalleById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el evento con id " + id));

        if (!esGestor && evento.getEstado() != EstadoEvento.PUBLICADO && evento.getEstado() != EstadoEvento.FINALIZADO) {
            throw new RecursoNoEncontradoException("No existe el evento con id " + id);
        }

        return enriquecerConPlazas(evento);
    }

    @Override
    @Transactional
    public EventoResponse crearEvento(EventoRequest request, String emailOrganizador) {
        Usuario organizador = usuarioRepository.findByEmail(emailOrganizador)
                .orElseThrow(() -> new RecursoNoEncontradoException("Organizador no encontrado"));

        Lugar lugar = lugarRepository.findById(request.lugarId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el lugar con id " + request.lugarId()));

        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoría con id " + request.categoriaId()));

        if (request.aforoMaximo() > lugar.getAforoMaximo()) {
            throw new ReglaNegocioException("El aforo del evento supera el máximo permitido en " + lugar.getNombre() + " (" + lugar.getAforoMaximo() + ")");
        }
        if (eventoRepository.existeSolapamientoLugar(lugar.getId(), request.inicio(), request.fin())) {
            throw new ConflictoException("Ya existe otro evento activo en " + lugar.getNombre() + " en ese tramo horario");
        }

        Evento evento = eventoMapper.toEntity(request);
        evento.setEstado(EstadoEvento.BORRADOR);
        evento.setLugar(lugar);
        evento.setCategoria(categoria);
        evento.setOrganizador(organizador);
        evento.setCursos(resolverCursos(request.cursosIds()));

        Evento guardado = eventoRepository.save(evento);
        log.info("Evento creado en BORRADOR: id={}, titulo='{}'", guardado.getId(), guardado.getTitulo());
        return enriquecerConPlazas(guardado);
    }

    @Override
    @Transactional
    public EventoResponse editarEvento(Long id, EventoRequest request, String emailSolicitante) {
        Evento evento = eventoRepository.findWithDetalleById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el evento con id " + id));

        Usuario solicitante = usuarioRepository.findByEmail(emailSolicitante)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        verificarPropiedad(evento, solicitante);

        if (evento.getEstado() == EstadoEvento.CANCELADO || evento.getEstado() == EstadoEvento.FINALIZADO) {
            throw new ReglaNegocioException("No se puede editar un evento cancelado o finalizado");
        }

        Lugar nuevoLugar = lugarRepository.findById(request.lugarId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el lugar con id " + request.lugarId()));

        Categoria nuevaCategoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoría con id " + request.categoriaId()));

        if (request.aforoMaximo() > nuevoLugar.getAforoMaximo()) {
            throw new ReglaNegocioException("El aforo del evento supera el máximo permitido en " + nuevoLugar.getNombre());
        }
        if (eventoRepository.existeSolapamientoLugarExcluyendo(nuevoLugar.getId(), id, request.inicio(), request.fin())) {
            throw new ConflictoException("Ya existe otro evento activo en " + nuevoLugar.getNombre() + " en ese tramo horario");
        }

        boolean huboCambioCritico = false;
        if (evento.getEstado() == EstadoEvento.PUBLICADO) {
            if (!Objects.equals(evento.getInicio(), request.inicio())) {
                registrarCambio(evento, "inicio", String.valueOf(evento.getInicio()), String.valueOf(request.inicio()), solicitante);
                huboCambioCritico = true;
            }
            if (!Objects.equals(evento.getFin(), request.fin())) {
                registrarCambio(evento, "fin", String.valueOf(evento.getFin()), String.valueOf(request.fin()), solicitante);
                huboCambioCritico = true;
            }
            if (!Objects.equals(evento.getLugar().getId(), nuevoLugar.getId())) {
                registrarCambio(evento, "lugar", evento.getLugar().getNombre(), nuevoLugar.getNombre(), solicitante);
                huboCambioCritico = true;
            }
        }

        eventoMapper.updateEntityFromRequest(request, evento);
        evento.setLugar(nuevoLugar);
        evento.setCategoria(nuevaCategoria);
        evento.setCursos(resolverCursos(request.cursosIds()));

        Evento actualizado = eventoRepository.save(evento);

        if (huboCambioCritico) {
            notificarInscritos(actualizado, TipoNotificacion.EVENTO_MODIFICADO,
                    "Se ha modificado el horario o lugar del evento: " + actualizado.getTitulo());
        }

        return enriquecerConPlazas(actualizado);
    }

    @Override
    @Transactional
    public EventoResponse cambiarEstado(Long id, EstadoEvento nuevoEstado, String emailSolicitante) {
        Evento evento = eventoRepository.findWithDetalleById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el evento con id " + id));

        Usuario solicitante = usuarioRepository.findByEmail(emailSolicitante)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        verificarPropiedad(evento, solicitante);

        EstadoEvento actual = evento.getEstado();
        boolean transicionValida = switch (actual) {
            case BORRADOR -> nuevoEstado == EstadoEvento.PUBLICADO || nuevoEstado == EstadoEvento.CANCELADO;
            case PUBLICADO -> nuevoEstado == EstadoEvento.FINALIZADO || nuevoEstado == EstadoEvento.CANCELADO;
            case FINALIZADO, CANCELADO -> false;
        };

        if (!transicionValida) {
            throw new ReglaNegocioException("Transición de estado no válida: " + actual + " -> " + nuevoEstado);
        }

        evento.setEstado(nuevoEstado);
        Evento guardado = eventoRepository.save(evento);

        if (nuevoEstado == EstadoEvento.CANCELADO) {
            notificarInscritos(guardado, TipoNotificacion.EVENTO_CANCELADO,
                    "El evento ha sido cancelado: " + guardado.getTitulo());
        }

        return enriquecerConPlazas(guardado);
    }

    @Override
    @Transactional
    public int procesarEventosFinalizados() {
        return eventoRepository.finalizarEventosVencidos(LocalDateTime.now());
    }

    @Override
    @Transactional
    public int enviarRecordatoriosProximos() {
        LocalDateTime ahora = LocalDateTime.now();
        int enviados = 0;

        List<Evento> eventos24h = eventoRepository.findByEstadoAndInicioBetweenOrderByInicioAsc(
                EstadoEvento.PUBLICADO, ahora.plusHours(23).plusMinutes(45), ahora.plusHours(24).plusMinutes(15));
        for (Evento e : eventos24h) {
            enviados += enviarRecordatorioUnico(e, TipoNotificacion.RECORDATORIO_24H,
                    "Recordatorio (24h): mañana comienza el evento " + e.getTitulo());
        }

        List<Evento> eventos1h = eventoRepository.findByEstadoAndInicioBetweenOrderByInicioAsc(
                EstadoEvento.PUBLICADO, ahora.plusMinutes(45), ahora.plusHours(1).plusMinutes(15));
        for (Evento e : eventos1h) {
            enviados += enviarRecordatorioUnico(e, TipoNotificacion.RECORDATORIO_1H,
                    "Recordatorio (1h): en breve comienza el evento " + e.getTitulo());
        }

        return enviados;
    }

    private int enviarRecordatorioUnico(Evento evento, TipoNotificacion tipo, String mensaje) {
        int count = 0;
        List<Inscripcion> asistentes = inscripcionRepository.findByEventoIdAndEstadoOrderByCreadaEnAsc(
                evento.getId(), EstadoInscripcion.CON_PLAZA);
        for (Inscripcion ins : asistentes) {
            Usuario u = ins.getUsuario();
            if (!notificacionRepository.existsByUsuarioIdAndTipoAndRecursoAndRecursoId(
                    u.getId(), tipo, "EVENTO", evento.getId())) {
                notificacionService.crearNotificacion(u, tipo, mensaje, "EVENTO", evento.getId());
                count++;
            }
        }
        return count;
    }

    private void verificarPropiedad(Evento evento, Usuario solicitante) {
        if (solicitante.getRol() != Rol.ADMIN && !evento.getOrganizador().getId().equals(solicitante.getId())) {
            throw new AccesoDenegadoException("No tienes permiso para modificar un evento de otro organizador");
        }
    }

    private Set<Curso> resolverCursos(Set<Long> cursosIds) {
        if (cursosIds == null || cursosIds.isEmpty()) {
            return new HashSet<>();
        }
        return new HashSet<>(cursoRepository.findAllById(cursosIds));
    }

    private void registrarCambio(Evento evento, String campo, String anterior, String nuevo, Usuario autor) {
        cambioEventoRepository.save(CambioEvento.builder()
                .evento(evento)
                .campo(campo)
                .valorAnterior(anterior)
                .valorNuevo(nuevo)
                .autor(autor)
                .build());
    }

    private void notificarInscritos(Evento evento, TipoNotificacion tipo, String mensaje) {
        inscripcionRepository.findByEventoId(evento.getId()).stream()
                .map(Inscripcion::getUsuario)
                .distinct()
                .forEach(u -> notificacionService.crearNotificacion(u, tipo, mensaje, "EVENTO", evento.getId()));
    }

    private EventoResponse enriquecerConPlazas(Evento evento) {
        EventoResponse base = eventoMapper.toBaseResponse(evento);
        long ocupadas = inscripcionRepository.countByEventoIdAndEstado(evento.getId(), EstadoInscripcion.CON_PLAZA);
        int libres = Math.max(0, evento.getAforoMaximo() - (int) ocupadas);
        return new EventoResponse(
                base.id(), base.titulo(), base.descripcion(), base.requisitos(),
                base.inicio(), base.fin(), base.estado(), base.aforoMaximo(), libres,
                base.fechaLimiteInscripcion(), base.lugarId(), base.lugarNombre(),
                base.categoriaId(), base.categoriaNombre(), base.categoriaIcono(), base.categoriaColor(),
                base.organizadorId(), base.organizadorNombre(), base.cursos()
        );
    }
}