package modelo;

/** Producto concreto del Factory Method: usuario de Jefatura (pertenece a una carrera). */
public class UsuarioJefatura extends Usuario {

    public UsuarioJefatura() { setRol("JEFATURA"); }

    @Override public boolean requiereCarrera() { return true; }
    @Override public String descripcionRol() { return "Jefatura"; }
}
