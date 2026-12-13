package dao;


import java.sql.SQLException;
import java.util.List;

/** Materias del alumno e historial académico. Escala 0-100, aprobatoria 70. */
public class AcademicoDAO implements IAcademicoDAO {

    private final IBitacoraDAO bitacora;   // delegación: el registro de cambios lo hace la bitácora

    public AcademicoDAO(IBitacoraDAO bitacora) { this.bitacora = bitacora; }

    private static String estatusPara(Double cal) {
        if (cal == null) return "Cursando";
        return cal >= MINIMA ? "Aprobada" : "Reprobada";
    }

    /** id_historial, materia, semestre, créditos, calificación, estatus */
    @Override public List<Object[]> historial(String matricula) throws SQLException {
        return Db.consulta("SELECT h.id_historial,m.nombre,m.semestre,m.creditos,h.calificacion,h.estatus "
                + "FROM historial_academico h JOIN materia m ON m.id_materia=h.id_materia "
                + "WHERE h.matricula=? ORDER BY m.semestre,m.nombre", matricula);
    }

    @Override public void asignar(String matricula, int idMateria, Integer idGrupo, Double cal) throws SQLException {
        Db.ejecutar("INSERT INTO historial_academico(matricula,id_materia,id_grupo,calificacion,estatus) VALUES(?,?,?,?,?)",
                matricula, idMateria, idGrupo, cal, estatusPara(cal));
        Object m = Db.escalar("SELECT nombre FROM materia WHERE id_materia=?", idMateria);
        bitacora.registrar("AGREGAR_MATERIA", "Agregó la materia " + m + " al alumno " + matricula
                + (cal == null ? "" : " con calificación " + cal));
    }

    @Override public void actualizarCalificacion(int idHistorial, String matricula, Double cal) throws SQLException {
        Db.ejecutar("UPDATE historial_academico SET calificacion=?,estatus=? WHERE id_historial=?",
                cal, estatusPara(cal), idHistorial);
        bitacora.registrar("EDITAR_CALIFICACION", "Cambió la calificación (registro " + idHistorial
                + ") del alumno " + matricula + " a " + (cal == null ? "sin calificación" : cal));
    }

    @Override public void quitar(int idHistorial, String matricula, String materia) throws SQLException {
        Db.ejecutar("DELETE FROM historial_academico WHERE id_historial=?", idHistorial);
        bitacora.registrar("QUITAR_MATERIA", "Quitó la materia " + materia + " al alumno " + matricula);
    }

    /** promedio, créditos aprobados, total, aprobadas, reprobadas, cursando */
    @Override public Object[] resumen(String matricula) throws SQLException {
        return Db.consulta("SELECT AVG(h.calificacion),"
                + "COALESCE(SUM(CASE WHEN h.estatus='Aprobada' THEN m.creditos ELSE 0 END),0),COUNT(*),"
                + "COALESCE(SUM(h.estatus='Aprobada'),0),COALESCE(SUM(h.estatus='Reprobada'),0),"
                + "COALESCE(SUM(h.estatus='Cursando'),0) "
                + "FROM historial_academico h JOIN materia m ON m.id_materia=h.id_materia WHERE h.matricula=?",
                matricula).get(0);
    }
}
