package dao;


import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Modelos.Carrera;
import modelo.Modelos.Grupo;
import modelo.Modelos.Materia;
import util.Sesion;

/** Carreras, grupos y materias. */
public class CatalogoDAO implements ICatalogoDAO {

    private final IBitacoraDAO bitacora;   // delegación: el registro de cambios lo hace la bitácora

    public CatalogoDAO(IBitacoraDAO bitacora) { this.bitacora = bitacora; }

    private static int n(Object o) { return Db.n(o); }

    @Override public List<Carrera> carreras() throws SQLException {
        List<Carrera> l = new ArrayList<>();
        for (Object[] f : Db.consulta("SELECT id_carrera,clave,nombre FROM carrera ORDER BY clave"))
            l.add(new Carrera(n(f[0]), (String) f[1], (String) f[2]));
        return l;
    }

    /** Jefatura solo ve su carrera; control escolar ve todas. */
    @Override public List<Carrera> carrerasPermitidas() throws SQLException {
        List<Carrera> l = carreras();
        if (Sesion.getInstancia().esJefatura()) l.removeIf(c -> c.id != Sesion.getInstancia().getIdCarrera());
        return l;
    }

    @Override public void agregarCarrera(String clave, String nombre) throws SQLException {
        Db.ejecutar("INSERT INTO carrera(clave,nombre) VALUES(?,?)", clave.toUpperCase(), nombre);
        bitacora.registrar("CREAR_CARRERA", "Agregó la carrera " + clave.toUpperCase() + " - " + nombre);
    }

    private static Grupo aGrupo(Object[] f) {
        return new Grupo(n(f[0]), (String) f[1], n(f[2]), n(f[3]), (String) f[4], n(f[5]));
    }

    private static final String SEL_GRUPO = "SELECT g.id_grupo,g.nombre,g.semestre,g.id_carrera,c.clave,"
            + "(SELECT COUNT(*) FROM alumno a WHERE a.id_grupo=g.id_grupo) "
            + "FROM grupo g JOIN carrera c ON c.id_carrera=g.id_carrera ";

    @Override public List<Grupo> grupos(Integer idCarrera, String texto) throws SQLException {
        StringBuilder sql = new StringBuilder(SEL_GRUPO + "WHERE (g.nombre LIKE ? OR c.clave LIKE ?)");
        List<Object> p = new ArrayList<>();
        p.add("%" + texto + "%");
        p.add("%" + texto + "%");
        if (idCarrera != null) { sql.append(" AND g.id_carrera=?"); p.add(idCarrera); }
        sql.append(" ORDER BY c.clave,g.nombre");
        List<Grupo> l = new ArrayList<>();
        for (Object[] f : Db.consulta(sql.toString(), p.toArray())) l.add(aGrupo(f));
        return l;
    }

    @Override public Grupo obtenerGrupo(int id) throws SQLException {
        List<Object[]> r = Db.consulta(SEL_GRUPO + "WHERE g.id_grupo=?", id);
        return r.isEmpty() ? null : aGrupo(r.get(0));
    }

    @Override public void crearGrupo(String nombre, int semestre, int idCarrera) throws SQLException {
        Db.ejecutar("INSERT INTO grupo(nombre,semestre,id_carrera) VALUES(?,?,?)", nombre, semestre, idCarrera);
        bitacora.registrar("CREAR_GRUPO", "Creó el grupo " + nombre + " (semestre " + semestre + ")");
    }

    @Override public List<Materia> materias(Integer idCarrera) throws SQLException {
        String sql = "SELECT id_materia,nombre,semestre,creditos,id_carrera FROM materia"
                + (idCarrera == null ? "" : " WHERE id_carrera=?") + " ORDER BY semestre,nombre";
        List<Object[]> r = idCarrera == null ? Db.consulta(sql) : Db.consulta(sql, idCarrera);
        List<Materia> l = new ArrayList<>();
        for (Object[] f : r) l.add(new Materia(n(f[0]), (String) f[1], n(f[2]), n(f[3]), n(f[4])));
        return l;
    }

    @Override public void crearMateria(String nombre, int semestre, int creditos, int idCarrera) throws SQLException {
        Db.ejecutar("INSERT INTO materia(nombre,semestre,creditos,id_carrera) VALUES(?,?,?,?)",
                nombre, semestre, creditos, idCarrera);
        bitacora.registrar("CREAR_MATERIA", "Creó la materia " + nombre + " (semestre " + semestre + ", " + creditos + " créditos)");
    }
}
