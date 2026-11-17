package es.safareyes.educago.dto.request;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = FechasEventoValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface FechasEventoValidas {
    String message() default "La fecha de fin debe ser posterior al inicio y la fecha límite anterior o igual al inicio";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}