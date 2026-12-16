package modelo;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Prueba de integración: requiere PostgreSQL encendido con la BD tiendasw
 * creada y llenada con los scripts de sql/ (00_crear_bd.sql, creacion.sql, llenado.sql).
 */
class ClienteIT {

    @Test
    void clienteConContrasenaCorrectaSeEncuentra() throws Exception {
        Cliente oCli = new Cliente();
        oCli.setClave("opp026");
        oCli.setPsswd("123456");

        assertTrue(oCli.buscarCvePwd());
    }
}
