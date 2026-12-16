package modelo;

import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * Genera el texto CSV del catálogo de artículos: separador coma, fin de línea CRLF,
 * comillas según RFC 4180 y BOM al inicio para que Excel lo abra como UTF-8.
 */
public class ExportadorCSV {

    public static final String BOM = "\uFEFF";
    public static final String FIN_LINEA = "\r\n";
    public static final String[] COLUMNAS = {
        "Clave", "Nombre", "Marca", "Categoría", "Precio", "Existencia",
        "Fecha de salida", "Requisitos de hardware", "Requisitos de software", "Descripción"
    };

    public String generar(Articulo[] arrArticulos) {
        StringBuilder sb = new StringBuilder(BOM);
        agregarFila(sb, COLUMNAS);
        if (arrArticulos != null) {
            SimpleDateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd");
            for (Articulo oArt : arrArticulos) {
                if (oArt == null) {
                    continue;
                }
                agregarFila(sb, new String[] {
                    oArt.getClave(),
                    oArt.getNombre(),
                    oArt.getMarca(),
                    oArt.getTipo(),
                    String.format(Locale.US, "%.2f", oArt.getPrecio()),
                    String.valueOf(oArt.getExistencia()),
                    oArt.getFechaSalida() == null ? "" : formatoFecha.format(oArt.getFechaSalida()),
                    oArt.getRequisitosHW(),
                    oArt.getRequisitosSW(),
                    oArt.getDescripcion()
                });
            }
        }
        return sb.toString();
    }

    private void agregarFila(StringBuilder sb, String[] campos) {
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapar(campos[i]));
        }
        sb.append(FIN_LINEA);
    }

    /** Pone el campo entre comillas si tiene coma, comillas o saltos de línea, y duplica las comillas internas. */
    static String escapar(String campo) {
        if (campo == null) {
            return "";
        }
        if (campo.contains(",") || campo.contains("\"") || campo.contains("\n") || campo.contains("\r")) {
            return "\"" + campo.replace("\"", "\"\"") + "\"";
        }
        return campo;
    }
}
