package modelo.filtro;

import java.io.IOException;
import java.util.Locale;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Las vistas usan rutas relativas (images/x.jpg, imagenes/SW0000N.jpg), así que el
 * navegador las pide dentro de /faces/. JSF 2.1 las pasaba al servlet por defecto,
 * pero Faces 4 ya no lo hace y responde con error 500. Este filtro reenvía esas
 * peticiones de recursos estáticos a su ruta real fuera de /faces/.
 */
@WebFilter("/faces/*")
public class FiltroRecursos implements Filter {

    private static final String[] EXTENSIONES = {
        ".jpg", ".jpeg", ".gif", ".png", ".css", ".js", ".ico"
    };

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String pathInfo = ((HttpServletRequest) request).getPathInfo();
        if (esRecursoEstatico(pathInfo)) {
            request.getRequestDispatcher(pathInfo).forward(request, response);
        } else {
            chain.doFilter(request, response);
        }
    }

    private boolean esRecursoEstatico(String pathInfo) {
        if (pathInfo == null) {
            return false;
        }
        String ruta = pathInfo.toLowerCase(Locale.ROOT);
        // Un forward sí llega a WEB-INF y META-INF: esas carpetas no se reenvían.
        if (ruta.startsWith("/web-inf/") || ruta.startsWith("/meta-inf/")) {
            return false;
        }
        for (String extension : EXTENSIONES) {
            if (ruta.endsWith(extension)) {
                return true;
            }
        }
        return false;
    }
}
