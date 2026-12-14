package com.example.backend.validation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RunValidatorTest {

    @Test
    void aceptaRunConDigitoVerificadorCorrecto() {
        assertTrue(RunValidator.esValido("190110222"));
        assertTrue(RunValidator.esValido("111111111"));
        assertTrue(RunValidator.esValido("20987654K"));
        assertTrue(RunValidator.esValido("20987654k"));      // k minúscula
        assertTrue(RunValidator.esValido("19.011.022-2"));   // con puntos y guion
    }

    @Test
    void rechazaRunConDigitoVerificadorIncorrecto() {
        assertFalse(RunValidator.esValido("19011022K"));     // el DV correcto es 2
        assertFalse(RunValidator.esValido("209876543"));     // el DV correcto es K
    }

    @Test
    void rechazaFormatoInvalido() {
        assertFalse(RunValidator.esValido("123"));
        assertFalse(RunValidator.esValido("abcdefghi"));
        assertFalse(RunValidator.esValido(null));
    }
}
