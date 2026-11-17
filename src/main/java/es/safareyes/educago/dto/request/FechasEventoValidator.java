package es.safareyes.educago.dto.request;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class FechasEventoValidator implements ConstraintValidator<FechasEventoValidas, EventoRequest> {

    @Override
    public boolean isValid(EventoRequest req, ConstraintValidatorContext context) {
        if (req == null || req.inicio() == null || req.fin() == null) {
            return true;
        }
        boolean finValido = req.fin().isAfter(req.inicio());
        boolean limiteValido = req.fechaLimiteInscripcion() == null
                || !req.fechaLimiteInscripcion().isAfter(req.inicio());
        return finValido && limiteValido;
    }
}