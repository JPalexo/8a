package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

/**
 * Prueba de integración: requiere PostgreSQL encendido con la BD tiendasw
 * creada y llenada con los scripts de sql/ (00_crear_bd.sql, creacion.sql, llenado.sql).
 */
class ExportadorCSVIT {

    @Test
    void exportaLosArticulosActivosDeLaBaseDeDatos() throws Exception {
        Articulo[] arrArticulos = new Articulo().buscarTodos();
        String csv = new ExportadorCSV().generar(arrArticulos);

        assertEquals(4, arrArticulos.length);
        for (String clave : new String[] { "SW00001", "SW00002", "SW00003", "SW00004" }) {
            assertTrue(csv.contains("\r\n" + clave + ","), "falta la fila de " + clave);
        }
        // Los acentos de la BD (LATIN1) llegan bien y se codifican en UTF-8.
        assertTrue(csv.contains(",Ofimática,"));
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        assertEquals((byte) 0xEF, bytes[0]);
        assertEquals((byte) 0xBB, bytes[1]);
        assertEquals((byte) 0xBF, bytes[2]);
    }
}
