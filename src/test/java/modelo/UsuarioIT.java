package modelo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Prueba de integración: requiere PostgreSQL encendido con la BD tiendasw
 * creada y llenada con los scripts de sql/ (00_crear_bd.sql, creacion.sql, llenado.sql).
 */
class UsuarioIT {

    @Test
    void adminConContrasenaCorrectaSeEncuentra() throws Exception {
        Usuario oUsu = new Usuario();
        oUsu.setClave("admin");
        oUsu.setPsswd("123456");

        assertTrue(oUsu.buscarCvePwd());
    }

    @Test
    void adminConContrasenaErroneaNoSeEncuentra() throws Exception {
        Usuario oUsu = new Usuario();
        oUsu.setClave("admin");
        oUsu.setPsswd("999999");

        assertFalse(oUsu.buscarCvePwd());
    }
}
