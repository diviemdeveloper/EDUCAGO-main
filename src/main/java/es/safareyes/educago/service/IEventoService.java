package es.safareyes.educago.service;

import es.safareyes.educago.dto.request.EventoRequest;
import es.safareyes.educago.dto.response.EventoCalendarioView;
import es.safareyes.educago.dto.response.EventoResponse;
import es.safareyes.educago.modelo.EstadoEvento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface IEventoService {

    Page<EventoResponse> listarEventos(
            Long categoriaId, Long cursoId, String texto,
            LocalDateTime desde, LocalDateTime hasta,
            boolean esGestor, Pageable pageable);

    Map<LocalDate, List<EventoCalendarioView>> obtenerCalendario(int mes, int anio);

    EventoResponse obtenerPorId(Long id, boolean esGestor);

    EventoResponse crearEvento(EventoRequest request, String emailOrganizador);

    EventoResponse editarEvento(Long id, EventoRequest request, String emailSolicitante);

    EventoResponse cambiarEstado(Long id, EstadoEvento nuevoEstado, String emailSolicitante);

    int procesarEventosFinalizados();

    int enviarRecordatoriosProximos();
}