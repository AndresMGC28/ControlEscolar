package fabrica;

import modelo.Usuario;


public abstract class UsuarioCreator {

    public abstract Usuario crearUsuario();


    public Usuario nuevo(String nombre, String apellidos, int edad, String correo,
                         String contraseña, Integer idCarrera) {
        Usuario u = crearUsuario();
        if (u.requiereCarrera() && idCarrera == null)
            throw new IllegalArgumentException("La jefatura necesita una carrera.");
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setEdad(edad);
        u.setCorreo(correo);
        u.setContraseña(contraseña);
        u.setIdCarrera(u.requiereCarrera() ? idCarrera : null);
        return u;
    }


    public static UsuarioCreator para(String rol) {
        if ("JEFATURA".equals(rol)) return new JefaturaCreator();
        return new ControlCreator();
    }
}
