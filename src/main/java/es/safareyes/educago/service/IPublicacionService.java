package es.safareyes.educago.service;

import es.safareyes.educago.dto.request.PublicacionRequest;
import es.safareyes.educago.dto.response.PublicacionResponse;

import java.util.List;

public interface IPublicacionService {

    PublicacionResponse crearPublicacion(Long eventoId, PublicacionRequest request, String email);

    List<PublicacionResponse> listarPorEvento(Long eventoId);
}