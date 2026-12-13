package fabrica;

import modelo.Usuario;
import modelo.UsuarioControl;


public class ControlCreator extends UsuarioCreator {
    @Override public Usuario crearUsuario() { return new UsuarioControl(); }
}
