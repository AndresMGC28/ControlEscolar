package dao;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import modelo.Modelos.Carrera;
import modelo.Modelos.Grupo;
import modelo.Modelos.Materia;
import modelo.Usuario;

/**
 * Singleton + Delegation.
 * Las páginas hablan SOLO con este servicio; él implementa las cinco interfaces DAO
 * y delega cada llamada en la implementación concreta (que puede cambiarse sin tocar las páginas).
 */
public final class ServicioEscolar implements IBitacoraDAO, IUsuarioDAO, ICatalogoDAO, IAlumnoDAO, IAcademicoDAO {

    private static ServicioEscolar instancia;

    private final IBitacoraDAO bitacora;
    private final IUsuarioDAO usuarios;
    private final ICatalogoDAO catalogo;
    private final IAlumnoDAO alumnos;
    private final IAcademicoDAO academico;

    private ServicioEscolar() {
        IBitacoraDAO b = new BitacoraDAO();
        this.bitacora = b;
        this.usuarios = new UsuarioDAO(b);
        this.catalogo = new CatalogoDAO(b);
        this.alumnos = new AlumnoDAO(b);
        this.academico = new AcademicoDAO(b);
    }

    public static synchronized ServicioEscolar getInstancia() {
        if (instancia == null) instancia = new ServicioEscolar();
        return instancia;
    }

    // ---- IBitacoraDAO
    @Override public void registrar(String accion, String descripcion) { bitacora.registrar(accion, descripcion); }
    @Override public List<Object[]> listarBitacora() throws SQLException { return bitacora.listarBitacora(); }

    // ---- IUsuarioDAO (incluye IDao<Usuario>)
    @Override public boolean insertar(Usuario u) throws SQLException { return usuarios.insertar(u); }
    @Override public boolean actualizar(Usuario u) throws SQLException { return usuarios.actualizar(u); }
    @Override public boolean eliminar(int id) throws SQLException { return usuarios.eliminar(id); }
    @Override public List<Usuario> listar() throws SQLException { return usuarios.listar(); }
    @Override public List<Usuario> listarPorRol(String rol) throws SQLException { return usuarios.listarPorRol(rol); }
    @Override public Usuario obtener(int id) throws SQLException { return usuarios.obtener(id); }
    @Override public boolean login(String correo, String pass) throws SQLException { return usuarios.login(correo, pass); }
    @Override public boolean loginAdmin(String correo, String pass) throws SQLException { return usuarios.loginAdmin(correo, pass); }
    @Override public boolean existeCorreo(String correo, int exceptoId) throws SQLException { return usuarios.existeCorreo(correo, exceptoId); }
    @Override public void cambiarEstatus(int id, String correo, String estatus) throws SQLException { usuarios.cambiarEstatus(id, correo, estatus); }

    // ---- ICatalogoDAO
    @Override public List<Carrera> carreras() throws SQLException { return catalogo.carreras(); }
    @Override public List<Carrera> carrerasPermitidas() throws SQLException { return catalogo.carrerasPermitidas(); }
    @Override public void agregarCarrera(String clave, String nombre) throws SQLException { catalogo.agregarCarrera(clave, nombre); }
    @Override public List<Grupo> grupos(Integer idCarrera, String texto) throws SQLException { return catalogo.grupos(idCarrera, texto); }
    @Override public Grupo obtenerGrupo(int id) throws SQLException { return catalogo.obtenerGrupo(id); }
    @Override public void crearGrupo(String nombre, int semestre, int idCarrera) throws SQLException { catalogo.crearGrupo(nombre, semestre, idCarrera); }
    @Override public List<Materia> materias(Integer idCarrera) throws SQLException { return catalogo.materias(idCarrera); }
    @Override public void crearMateria(String nombre, int semestre, int creditos, int idCarrera) throws SQLException {
        catalogo.crearMateria(nombre, semestre, creditos, idCarrera);
    }

    // ---- IAlumnoDAO
    @Override public List<Object[]> porGrupo(int idGrupo) throws SQLException { return alumnos.porGrupo(idGrupo); }
    @Override public Object[] obtener(String matricula) throws SQLException { return alumnos.obtener(matricula); }
    @Override public boolean existe(String matricula) throws SQLException { return alumnos.existe(matricula); }
    @Override public void insertar(String matricula, String nombre, String correo, Date fechaNac, String telefono,
                                   int idCarrera, Integer idGrupo) throws SQLException {
        alumnos.insertar(matricula, nombre, correo, fechaNac, telefono, idCarrera, idGrupo);
    }
    @Override public void actualizar(String matricula, String nombre, String correo, Date fechaNac, String telefono,
                                     int idCarrera, Integer idGrupo) throws SQLException {
        alumnos.actualizar(matricula, nombre, correo, fechaNac, telefono, idCarrera, idGrupo);
    }
    @Override public void mover(String matricula, int idGrupoNuevo, String detalle) throws SQLException { alumnos.mover(matricula, idGrupoNuevo, detalle); }
    @Override public void eliminar(String matricula, String nombre) throws SQLException { alumnos.eliminar(matricula, nombre); }

    // ---- IAcademicoDAO
    @Override public List<Object[]> historial(String matricula) throws SQLException { return academico.historial(matricula); }
    @Override public void asignar(String matricula, int idMateria, Integer idGrupo, Double cal) throws SQLException {
        academico.asignar(matricula, idMateria, idGrupo, cal);
    }
    @Override public void actualizarCalificacion(int idHistorial, String matricula, Double cal) throws SQLException {
        academico.actualizarCalificacion(idHistorial, matricula, cal);
    }
    @Override public void quitar(int idHistorial, String matricula, String materia) throws SQLException { academico.quitar(idHistorial, matricula, materia); }
    @Override public Object[] resumen(String matricula) throws SQLException { return academico.resumen(matricula); }
}
