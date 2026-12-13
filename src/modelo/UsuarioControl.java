public class UsuarioControl extends Usuario {
    public UsuarioControl(int id, String nombre, String apellidos, String correo, Integer idCarrera) {
        super(id, nombre, apellidos, correo, "CONTROL", idCarrera);
    }

    @Override
    public boolean requiereCarrera() {
        return false;
    }

    @Override
    public String descripcionRol() {
        return "Control Escolar";
    }
}