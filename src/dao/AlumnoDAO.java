package dao;


import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/** Alta, edición, cambio de grupo y baja de alumnos. */
public class AlumnoDAO implements IAlumnoDAO {

    private final IBitacoraDAO bitacora;   // delegación: el registro de cambios lo hace la bitácora

    public AlumnoDAO(IBitacoraDAO bitacora) { this.bitacora = bitacora; }

    /** matrícula, nombre, materias en curso */
    @Override public List<Object[]> porGrupo(int idGrupo) throws SQLException {
        return Db.consulta("SELECT a.matricula,a.nombre,COALESCE((SELECT GROUP_CONCAT(m.nombre SEPARATOR ', ') "
                + "FROM historial_academico h JOIN materia m ON m.id_materia=h.id_materia "
                + "WHERE h.matricula=a.matricula AND h.estatus='Cursando'),'—') "
                + "FROM alumno a WHERE a.id_grupo=? ORDER BY a.nombre", idGrupo);
    }

    /** 0 matrícula, 1 nombre, 2 correo, 3 fecha_nac, 4 teléfono, 5 id_carrera, 6 id_grupo, 7 clave carrera, 8 grupo, 9 edad */
    @Override public Object[] obtener(String matricula) throws SQLException {
        List<Object[]> r = Db.consulta("SELECT a.matricula,a.nombre,a.correo,a.fecha_nacimiento,a.telefono,"
                + "a.id_carrera,a.id_grupo,c.clave,COALESCE(g.nombre,'Sin grupo'),"
                + "TIMESTAMPDIFF(YEAR,a.fecha_nacimiento,CURDATE()) "
                + "FROM alumno a JOIN carrera c ON c.id_carrera=a.id_carrera "
                + "LEFT JOIN grupo g ON g.id_grupo=a.id_grupo WHERE a.matricula=?", matricula);
        return r.isEmpty() ? null : r.get(0);
    }

    @Override public boolean existe(String matricula) throws SQLException {
        return ((Number) Db.escalar("SELECT COUNT(*) FROM alumno WHERE matricula=?", matricula)).intValue() > 0;
    }

    @Override public void insertar(String matricula, String nombre, String correo, Date fechaNac, String telefono,
                                int idCarrera, Integer idGrupo) throws SQLException {
        Db.ejecutar("INSERT INTO alumno(matricula,nombre,correo,fecha_nacimiento,telefono,id_carrera,id_grupo) "
                + "VALUES(?,?,?,?,?,?,?)", matricula, nombre, correo, fechaNac, telefono, idCarrera, idGrupo);
        bitacora.registrar("ALTA_ALUMNO", "Dio de alta al alumno " + matricula + " - " + nombre);
    }

    @Override public void actualizar(String matricula, String nombre, String correo, Date fechaNac, String telefono,
                                  int idCarrera, Integer idGrupo) throws SQLException {
        Db.ejecutar("UPDATE alumno SET nombre=?,correo=?,fecha_nacimiento=?,telefono=?,id_carrera=?,id_grupo=? "
                + "WHERE matricula=?", nombre, correo, fechaNac, telefono, idCarrera, idGrupo, matricula);
        bitacora.registrar("EDITAR_ALUMNO", "Editó los datos del alumno " + matricula + " - " + nombre);
    }

    @Override public void mover(String matricula, int idGrupoNuevo, String detalle) throws SQLException {
        Db.ejecutar("UPDATE alumno SET id_grupo=? WHERE matricula=?", idGrupoNuevo, matricula);
        bitacora.registrar("MOVER_ALUMNO", detalle);
    }

    @Override public void eliminar(String matricula, String nombre) throws SQLException {
        Db.ejecutar("DELETE FROM alumno WHERE matricula=?", matricula);
        bitacora.registrar("BAJA_ALUMNO", "Eliminó al alumno " + matricula + " - " + nombre);
    }
}
