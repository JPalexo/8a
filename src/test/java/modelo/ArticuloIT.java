package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * Prueba de integración: requiere PostgreSQL encendido con la BD tiendasw
 * creada y llenada con los scripts de sql/ (00_crear_bd.sql, creacion.sql, llenado.sql).
 */
class ArticuloIT {

    @Test
    void buscarTodosDevuelveLosArticulosActivosDelScript() throws Exception {
        Articulo[] arrArticulos = new Articulo().buscarTodos();

        assertNotNull(arrArticulos);
        Map<String, Articulo> porClave = Arrays.stream(arrArticulos)
                .collect(Collectors.toMap(Articulo::getClave, Function.identity()));

        assertEquals("Office 2010", porClave.get("SW00001").getNombre());
        assertEquals("Windows 7 Ultimate 32 & 64 bits", porClave.get("SW00002").getNombre());
        assertEquals("AutoCAD", porClave.get("SW00003").getNombre());
        assertEquals("Rosetta Stone", porClave.get("SW00004").getNombre());

        for (Articulo oArt : arrArticulos) {
            assertEquals(0, oArt.getBajaLogica());
        }
    }

    @Test
    void buscarTodosConvierteLosTiposDeLasColumnas() throws Exception {
        Articulo[] arrArticulos = new Articulo().buscarTodos();
        Articulo oOffice = Arrays.stream(arrArticulos)
                .filter(a -> "SW00001".equals(a.getClave()))
                .findFirst()
                .orElseThrow();

        assertEquals("Microsoft", oOffice.getMarca());
        assertEquals("Ofimática", oOffice.getTipo());
        assertEquals(3000f, oOffice.getPrecio());
        assertNotNull(oOffice.getFechaSalida());
        assertTrue(oOffice.getExistencia() >= 0);
    }
}
