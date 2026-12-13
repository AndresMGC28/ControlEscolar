package util;

import dao.ServicioEscolar;
import fabrica.PantallaInicioCreator;
import javax.swing.JFrame;

public final class Sesion {

    private static Sesion instancia;

    private int idUsuario;           
    private String nombre, correo;
    private String rol;               
    private Integer idCarrera;        
    private String claveCarrera;

    private Sesion() {}

    public static synchronized Sesion getInstancia() {
        if (instancia == null) instancia = new Sesion();
        return instancia;
    }

    public void iniciar(int idUsuario, String nombre, String correo, String rol, Integer idCarrera, String claveCarrera) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.idCarrera = idCarrera;
        this.claveCarrera = claveCarrera;
    }

    public void limpiar() { iniciar(0, null, null, null, null, null); }

    public int getIdUsuario()      { return idUsuario; }
    public String getNombre()      { return nombre; }
    public String getCorreo()      { return correo; }
    public String getRol()         { return rol; }
    public Integer getIdCarrera()  { return idCarrera; }
    public String getClaveCarrera(){ return claveCarrera; }

    public boolean esAdmin()    { return "ADMIN".equals(rol); }
    public boolean esControl()  { return "CONTROL".equals(rol); }
    public boolean esJefatura() { return "JEFATURA".equals(rol); }

    public String etiqueta() {
        String r = esAdmin() ? "Administrador" : esControl() ? "Control Escolar" : "Jefatura " + claveCarrera;
        return r + "  ·  " + nombre;
    }


    public void irInicio(JFrame actual) {
        PantallaInicioCreator.para(rol).mostrar(actual);   // Factory Method
    }

    public void salir(JFrame actual) {
        ServicioEscolar.getInstancia().registrar("LOGOUT", "Cierre de sesión");
        limpiar();
        new pages.iniciar().setVisible(true);
        actual.dispose();
    }
}
