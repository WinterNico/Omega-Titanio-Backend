package com.example.backend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Anotación propia: valida formato Y dígito verificador del RUN chileno (módulo 11)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = RunValidator.class)
public @interface RunValido {
    String message() default "RUN inválido: revisa el dígito verificador (formato: 12345678K)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
