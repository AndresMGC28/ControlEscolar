package dao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import fabrica.UsuarioCreator;
import modelo.Usuario;
import util.Seguridad;
import util.Sesion;

/** Usuarios (control escolar / jefatura) e inicio de sesión. Implementa IDao<Usuario>. */
public class UsuarioDAO implements IUsuarioDAO {

    private static final String SEL = "SELECT u.id_usuario,u.nombres,u.apellidos,u.edad,u.correo,u.rol,"
            + "u.id_carrera,c.clave,u.estatus FROM usuario u LEFT JOIN carrera c ON c.id_carrera=u.id_carrera";

    private final IBitacoraDAO bitacora;   // delegación: el registro de cambios lo hace la bitácora

    public UsuarioDAO(IBitacoraDAO bitacora) { this.bitacora = bitacora; }

    private static Usuario aUsuario(Object[] f) {
        Usuario u = UsuarioCreator.para((String) f[5]).crearUsuario();   // Factory Method
        u.setId(Db.n(f[0]));
        u.setNombre((String) f[1]);
        u.setApellidos((String) f[2]);
        u.setEdad(Db.n(f[3]));
        u.setCorreo((String) f[4]);
        u.setRol((String) f[5]);
        u.setIdCarrera(f[6] == null ? null : Db.n(f[6]));
        u.setCarrera((String) f[7]);
        u.setEstatus((String) f[8]);
        return u;
    }

    private static String clave(Integer idCarrera) throws SQLException {
        if (idCarrera == null) return "";
        Object c = Db.escalar("SELECT clave FROM carrera WHERE id_carrera=?", idCarrera);
        return c == null ? "" : " / " + c;
    }

    // ------------------------------------------------------------ IDao<Usuario>
    @Override
    public boolean insertar(Usuario u) throws SQLException {
        int n = Db.ejecutar("INSERT INTO usuario(nombres,apellidos,edad,correo,contrasena,rol,id_carrera,creado_por) "
                + "VALUES(?,?,?,?,?,?,?,?)", u.getNombre(), u.getApellidos(), u.getEdad(), u.getCorreo().toLowerCase(),
                Seguridad.sha256(u.getContraseña()), u.getRol(), u.getIdCarrera(), Sesion.getInstancia().getIdUsuario());
        bitacora.registrar("CREAR_USUARIO", "Creó el usuario " + u.getCorreo().toLowerCase()
                + " (" + u.getRol() + clave(u.getIdCarrera()) + ")");
        return n > 0;
    }

    /** Si getContraseña() viene vacío o null se conserva la contraseña actual. */
    @Override
    public boolean actualizar(Usuario u) throws SQLException {
        boolean cambiaPass = u.getContraseña() != null && !u.getContraseña().isEmpty();
        int n;
        if (!cambiaPass) {
            n = Db.ejecutar("UPDATE usuario SET nombres=?,apellidos=?,edad=?,correo=?,rol=?,id_carrera=? WHERE id_usuario=?",
                    u.getNombre(), u.getApellidos(), u.getEdad(), u.getCorreo().toLowerCase(), u.getRol(), u.getIdCarrera(), u.getId());
        } else {
            n = Db.ejecutar("UPDATE usuario SET nombres=?,apellidos=?,edad=?,correo=?,rol=?,id_carrera=?,contrasena=? WHERE id_usuario=?",
                    u.getNombre(), u.getApellidos(), u.getEdad(), u.getCorreo().toLowerCase(), u.getRol(), u.getIdCarrera(),
                    Seguridad.sha256(u.getContraseña()), u.getId());
        }
        bitacora.registrar("EDITAR_USUARIO", "Editó el usuario " + u.getCorreo().toLowerCase()
                + " (" + u.getRol() + clave(u.getIdCarrera()) + ")" + (cambiaPass ? ", cambió contraseña" : ""));
        return n > 0;
    }

    @Override
    public boolean eliminar(int id) throws SQLException {
        Object correo = Db.escalar("SELECT correo FROM usuario WHERE id_usuario=?", id);
        int n = Db.ejecutar("DELETE FROM usuario WHERE id_usuario=?", id);
        if (n > 0) bitacora.registrar("ELIMINAR_USUARIO", "Eliminó el usuario " + correo);
        return n > 0;
    }

    @Override
    public List<Usuario> listar() throws SQLException {
        return listarPorRol(null);
    }

    // ------------------------------------------------------------ IUsuarioDAO
    @Override
    public List<Usuario> listarPorRol(String rol) throws SQLException {
        String sql = SEL + (rol == null ? "" : " WHERE u.rol=?") + " ORDER BY u.rol,u.nombres";
        List<Object[]> filas = rol == null ? Db.consulta(sql) : Db.consulta(sql, rol);
        List<Usuario> lista = new ArrayList<>();
        for (Object[] f : filas) lista.add(aUsuario(f));
        return lista;
    }

    @Override
    public Usuario obtener(int id) throws SQLException {
        List<Object[]> r = Db.consulta(SEL + " WHERE u.id_usuario=?", id);
        return r.isEmpty() ? null : aUsuario(r.get(0));
    }

    @Override
    public boolean login(String correo, String pass) throws SQLException {
        correo = correo.trim().toLowerCase();
        List<Object[]> r = Db.consulta(
                "SELECT u.id_usuario,CONCAT(u.nombres,' ',u.apellidos),u.rol,u.id_carrera,c.clave "
                + "FROM usuario u LEFT JOIN carrera c ON c.id_carrera=u.id_carrera "
                + "WHERE u.correo=? AND u.contrasena=? AND u.estatus='Activo'",
                correo, Seguridad.sha256(pass));
        if (r.isEmpty()) return false;
        Object[] f = r.get(0);
        Sesion.getInstancia().iniciar(Db.n(f[0]), (String) f[1], correo, (String) f[2],
                f[3] == null ? null : Db.n(f[3]), (String) f[4]);
        return true;
    }

    @Override
    public boolean loginAdmin(String correo, String pass) throws SQLException {
        correo = correo.trim().toLowerCase();
        List<Object[]> r = Db.consulta(
                "SELECT id_admin,nombre FROM administrador WHERE correo=? AND contrasena=?",
                correo, Seguridad.sha256(pass));
        if (r.isEmpty()) return false;
        Sesion.getInstancia().iniciar(Db.n(r.get(0)[0]), (String) r.get(0)[1], correo, "ADMIN", null, null);
        return true;
    }

    @Override
    public boolean existeCorreo(String correo, int exceptoId) throws SQLException {
        long n = ((Number) Db.escalar("SELECT COUNT(*) FROM usuario WHERE correo=? AND id_usuario<>?",
                correo.toLowerCase(), exceptoId)).longValue();
        long a = ((Number) Db.escalar("SELECT COUNT(*) FROM administrador WHERE correo=?",
                correo.toLowerCase())).longValue();
        return n + a > 0;
    }

    @Override
    public void cambiarEstatus(int id, String correo, String estatus) throws SQLException {
        Db.ejecutar("UPDATE usuario SET estatus=? WHERE id_usuario=?", estatus, id);
        bitacora.registrar("ESTATUS_USUARIO", "Cambió a " + estatus + " el usuario " + correo);
    }
}
