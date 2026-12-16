package modelo.validadores;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.faces.validator.ValidatorException;
import java.util.Date;
import java.util.GregorianCalendar;
import org.junit.jupiter.api.Test;

class ValidarFechaSalidaTest {

    private final ValidarFechaSalida validador = new ValidarFechaSalida();

    private static Date fecha(int anio, int mes, int dia) {
        return new GregorianCalendar(anio, mes - 1, dia).getTime();
    }

    @Test
    void aceptaFechaConAnioDeCuatroDigitos() {
        assertDoesNotThrow(() -> validador.validate(null, null, fecha(2015, 3, 15)));
        assertDoesNotThrow(() -> validador.validate(null, null, fecha(1012, 3, 24)));
    }

    @Test
    void rechazaFechaConAnioDeCincoDigitos() {
        ValidatorException e = assertThrows(ValidatorException.class,
                () -> validador.validate(null, null, fecha(10000, 1, 1)));
        assertEquals("fecha incorrecta", e.getFacesMessage().getSummary());
    }
}
