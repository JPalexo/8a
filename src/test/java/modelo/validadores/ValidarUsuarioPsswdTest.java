package modelo.validadores;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.faces.validator.ValidatorException;
import org.junit.jupiter.api.Test;

class ValidarUsuarioPsswdTest {

    private final ValidarUsuarioPsswd validador = new ValidarUsuarioPsswd();

    @Test
    void aceptaLetrasYNumerosDe6a12() {
        assertDoesNotThrow(() -> validador.validate(null, null, "123456"));
        assertDoesNotThrow(() -> validador.validate(null, null, "abc123XYZ789"));
    }

    @Test
    void rechazaContrasenaDemasiadoCorta() {
        ValidatorException e = assertThrows(ValidatorException.class,
                () -> validador.validate(null, null, "12345"));
        assertEquals("contraseña incorrecta", e.getFacesMessage().getSummary());
    }

    @Test
    void rechazaContrasenaDemasiadoLarga() {
        assertThrows(ValidatorException.class,
                () -> validador.validate(null, null, "1234567890123"));
    }

    @Test
    void rechazaCaracteresEspeciales() {
        assertThrows(ValidatorException.class, () -> validador.validate(null, null, "' or '1'='1"));
    }
}
