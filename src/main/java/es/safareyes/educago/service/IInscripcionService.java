package es.safareyes.educago.service;

import es.safareyes.educago.dto.request.InscripcionRequest;
import es.safareyes.educago.dto.response.InscripcionResponse;
import es.safareyes.educago.modelo.TipoInscripcion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IInscripcionService {

    InscripcionResponse inscribirse(Long eventoId, InscripcionRequest request, String email);

    void cancelarInscripcion(Long eventoId, String email);

    List<InscripcionResponse> listarMiAgenda(String email, TipoInscripcion tipo);

    Page<InscripcionResponse> listarInscritos(Long eventoId, String email, Pageable pageable);

    InscripcionResponse marcarAsistencia(Long eventoId, Long inscripcionId, Boolean asistio, String email);
}