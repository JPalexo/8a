package modelo.jbs;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import modelo.Cliente;
import modelo.Usuario;
import org.junit.jupiter.api.Test;

class IdentificadoTest {

    @Test
    void sinUsuarioNoEstaIdentificado() {
        Identificado oIdentificado = new Identificado();

        assertFalse(oIdentificado.isIdentificado());
        assertFalse(oIdentificado.isAdministrador());
        assertFalse(oIdentificado.isCliente());
    }

    @Test
    void usuarioEsAdministrador() {
        Identificado oIdentificado = new Identificado();
        Usuario oUsu = new Usuario();
        oIdentificado.setUsuario(oUsu);

        assertTrue(oIdentificado.isIdentificado());
        assertTrue(oIdentificado.isAdministrador());
        assertFalse(oIdentificado.isCliente());
        assertSame(oUsu, oIdentificado.getUsuario());
    }

    @Test
    void clienteEsCliente() {
        Identificado oIdentificado = new Identificado();
        oIdentificado.setUsuario(new Cliente());

        assertTrue(oIdentificado.isIdentificado());
        assertTrue(oIdentificado.isCliente());
        assertFalse(oIdentificado.isAdministrador());
    }

    @Test
    void alQuitarElUsuarioDejaDeEstarIdentificado() {
        Identificado oIdentificado = new Identificado();
        oIdentificado.setUsuario(new Usuario());
        oIdentificado.setUsuario(null);

        assertFalse(oIdentificado.isIdentificado());
        assertFalse(oIdentificado.isAdministrador());
        assertFalse(oIdentificado.isCliente());
    }
}
