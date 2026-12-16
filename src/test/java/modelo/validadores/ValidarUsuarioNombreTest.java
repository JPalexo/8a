package modelo.validadores;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.faces.validator.ValidatorException;
import org.junit.jupiter.api.Test;

class ValidarUsuarioNombreTest {

    private final ValidarUsuarioNombre validador = new ValidarUsuarioNombre();

    @Test
    void aceptaLetrasYNumerosDe3a20() {
        assertDoesNotThrow(() -> validador.validate(null, null, "admin"));
        assertDoesNotThrow(() -> validador.validate(null, null, "opp026"));
        assertDoesNotThrow(() -> validador.validate(null, null, "abc"));
    }

    @Test
    void rechazaNombreDemasiadoCorto() {
        ValidatorException e = assertThrows(ValidatorException.class,
                () -> validador.validate(null, null, "ab"));
        assertEquals("nombre incorrecto", e.getFacesMessage().getSummary());
    }

    @Test
    void rechazaCaracteresEspeciales() {
        assertThrows(ValidatorException.class, () -> validador.validate(null, null, "admin'--"));
        assertThrows(ValidatorException.class, () -> validador.validate(null, null, "jose perez"));
    }

    @Test
    void rechazaNombreDeMasDe20Caracteres() {
        assertThrows(ValidatorException.class,
                () -> validador.validate(null, null, "abcdefghijklmnopqrstu"));
    }
}
