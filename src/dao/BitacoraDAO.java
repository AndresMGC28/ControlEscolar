package dao;


import java.sql.SQLException;
import java.util.List;
import util.Sesion;

/** Registro de cambios: quién hizo qué y cuándo. */
public class BitacoraDAO implements IBitacoraDAO {

    private final IBitacoraDAO bitacora;   // delegación: el registro de cambios lo hace la bitácora

    public BitacoraDAO() { this.bitacora = this; }

    @Override public void registrar(String accion, String descripcion) {
        try {
            String usuario = Sesion.getInstancia().getCorreo() != null ? Sesion.getInstancia().getCorreo() : "(desconocido)";
            String rol = Sesion.getInstancia().getRol() != null ? Sesion.getInstancia().getRol() : "-";
            if (descripcion.length() > 255) descripcion = descripcion.substring(0, 255);
            Db.ejecutar("INSERT INTO bitacora(usuario,rol,accion,descripcion) VALUES(?,?,?,?)",
                    usuario, rol, accion, descripcion);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** usuario, rol, acción, detalle, fecha, hora (más recientes primero). */
    @Override public List<Object[]> listarBitacora() throws SQLException {
        return Db.consulta("SELECT usuario,rol,accion,descripcion,"
                + "DATE_FORMAT(fecha_hora,'%d/%m/%Y'),DATE_FORMAT(fecha_hora,'%H:%i:%s') "
                + "FROM bitacora ORDER BY id_bitacora DESC LIMIT 1000");
    }
}
