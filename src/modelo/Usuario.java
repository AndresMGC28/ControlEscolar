package modelo;

public abstract class Usuario {
    private int id;
    private String nombre;
    private String apellidos;
    private String correo;
    private String rol;
    private Integer idCarrera;

    public Usuario(int id, String nombre, String apellidos, String correo, String rol, Integer idCarrera) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.rol = rol;
        this.idCarrera = idCarrera;
    }

    public abstract boolean requiereCarrera();
    public abstract String descripcionRol();

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public Integer getIdCarrera() { return idCarrera; }
    public void setIdCarrera(Integer idCarrera) { this.idCarrera = idCarrera; }
}
