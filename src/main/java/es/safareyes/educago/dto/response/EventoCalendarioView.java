package es.safareyes.educago.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface EventoCalendarioView {
    LocalDate getDia();
    Long getId();
    String getTitulo();
    LocalDateTime getInicio();
    LocalDateTime getFin();
    String getCategoriaNombre();
    String getIcono();
    String getColor();
}