package fabrica;

import modelo.Usuario;
import modelo.UsuarioJefatura;


public class JefaturaCreator extends UsuarioCreator {
    @Override public Usuario crearUsuario() { return new UsuarioJefatura(); }
}
