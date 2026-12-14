package com.example.backend.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RunValidator implements ConstraintValidator<RunValido, String> {

    @Override
    public boolean isValid(String run, ConstraintValidatorContext context) {
        // El vacío lo reporta @NotBlank, aquí no se repite el error
        if (run == null || run.isBlank()) {
            return true;
        }
        return esValido(run);
    }

    // Algoritmo módulo 11: se recorre el cuerpo de derecha a izquierda multiplicando por 2,3,4,5,6,7,2,3...
    public static boolean esValido(String run) {
        if (run == null) {
            return false;
        }
        String limpio = run.replace(".", "").replace("-", "").trim().toUpperCase();
        if (!limpio.matches("^[0-9]{7,8}[0-9K]$")) {
            return false;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dvIngresado = limpio.charAt(limpio.length() - 1);

        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        char dvEsperado = (resto == 11) ? '0' : (resto == 10) ? 'K' : (char) ('0' + resto);

        return dvIngresado == dvEsperado;
    }
}
