package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Calendar;
import java.util.Date;

import org.junit.jupiter.api.Test;

class ExportadorCSVTest {

    private static final String ENCABEZADO = "Clave,Nombre,Marca,Categoría,Precio,Existencia,Fecha de salida,"
            + "Requisitos de hardware,Requisitos de software,Descripción\r\n";

    private final ExportadorCSV exportador = new ExportadorCSV();

    private static Date fecha(int anio, int mes, int dia) {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(anio, mes - 1, dia);
        return cal.getTime();
    }

    private static Articulo articulo(String descripcion) {
        Articulo oArt = new Articulo();
        oArt.setClave("SW00001");
        oArt.setNombre("Office 2010");
        oArt.setMarca("Microsoft");
        oArt.setTipo("Ofimática");
        oArt.setPrecio(3000f);
        oArt.setExistencia(4);
        oArt.setFechaSalida(fecha(2015, 3, 15));
        oArt.setRequisitosHW("RAM 256 MB");
        oArt.setRequisitosSW("Windows XP");
        oArt.setDescripcion(descripcion);
        return oArt;
    }

    /** Quita el BOM y el encabezado, y devuelve solo las filas de datos. */
    private String filas(String csv) {
        assertTrue(csv.startsWith(ExportadorCSV.BOM + ENCABEZADO));
        return csv.substring(ExportadorCSV.BOM.length() + ENCABEZADO.length());
    }

    @Test
    void empiezaConBomYEncabezado() {
        String csv = exportador.generar(new Articulo[] { articulo("Suite") });

        assertEquals('\uFEFF', csv.charAt(0));
        assertTrue(csv.startsWith(ExportadorCSV.BOM + ENCABEZADO));
    }

    @Test
    void articuloSimple() {
        String csv = exportador.generar(new Articulo[] { articulo("Suite de oficina") });

        assertEquals("SW00001,Office 2010,Microsoft,Ofimática,3000.00,4,2015-03-15,"
                + "RAM 256 MB,Windows XP,Suite de oficina\r\n", filas(csv));
    }

    @Test
    void campoConComaVaEntreComillas() {
        String csv = exportador.generar(new Articulo[] { articulo("Word, Excel y PowerPoint") });

        assertTrue(filas(csv).endsWith(",\"Word, Excel y PowerPoint\"\r\n"));
    }

    @Test
    void campoConComillasLasDuplica() {
        String csv = exportador.generar(new Articulo[] { articulo("Versión \"Hogar\"") });

        assertTrue(filas(csv).endsWith(",\"Versión \"\"Hogar\"\"\"\r\n"));
    }

    @Test
    void campoConSaltoDeLineaVaEntreComillas() {
        Articulo oArt = articulo("Suite");
        oArt.setRequisitosHW("Procesador: 500 MHz\nRAM: 256 MB");

        String csv = exportador.generar(new Articulo[] { oArt });

        assertTrue(filas(csv).contains(",\"Procesador: 500 MHz\nRAM: 256 MB\","));
    }

    @Test
    void precioConDosDecimalesYFechaIso() {
        Articulo oArt = articulo("Suite");
        oArt.setPrecio(7251.5f);
        oArt.setFechaSalida(fecha(2026, 12, 1));

        String csv = exportador.generar(new Articulo[] { oArt });

        assertTrue(filas(csv).contains(",7251.50,4,2026-12-01,"));
    }

    @Test
    void campoNuloQuedaVacio() {
        Articulo oArt = articulo(null);
        oArt.setFechaSalida(null);

        String csv = exportador.generar(new Articulo[] { oArt });

        assertEquals("SW00001,Office 2010,Microsoft,Ofimática,3000.00,4,,RAM 256 MB,Windows XP,\r\n", filas(csv));
    }

    @Test
    void variosArticulosUnaFilaCadaUno() {
        String csv = exportador.generar(new Articulo[] { articulo("A"), articulo("B") });

        assertEquals(2, filas(csv).split("\r\n").length);
    }

    @Test
    void arregloVacioSoloEncabezado() {
        assertEquals(ExportadorCSV.BOM + ENCABEZADO, exportador.generar(new Articulo[0]));
    }

    @Test
    void arregloNuloSoloEncabezado() {
        assertEquals(ExportadorCSV.BOM + ENCABEZADO, exportador.generar(null));
    }
}
