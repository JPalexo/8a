package modelo.jbs;

import java.io.OutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import modelo.Articulo;
import modelo.ExportadorCSV;

@Named("oExportacion")
@RequestScoped
public class ExportacionCatalogo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Descarga el catálogo (artículos activos) como catalogo_AAAAMMDD.csv. */
    public String exportar() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        try {
            Articulo[] arrArticulos = new Articulo().buscarTodos();
            byte[] contenido = new ExportadorCSV().generar(arrArticulos).getBytes(StandardCharsets.UTF_8);
            String nombre = "catalogo_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";

            ExternalContext ec = facesContext.getExternalContext();
            ec.responseReset();
            ec.setResponseContentType("text/csv; charset=UTF-8");
            ec.setResponseContentLength(contenido.length);
            ec.setResponseHeader("Content-Disposition", "attachment; filename=\"" + nombre + "\"");
            OutputStream out = ec.getResponseOutputStream();
            out.write(contenido);
            out.flush();
            facesContext.responseComplete();
        } catch (Exception e) {
            e.printStackTrace();
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "No fue posible exportar el catálogo, intente más tarde", null));
        }
        return null;
    }
}
