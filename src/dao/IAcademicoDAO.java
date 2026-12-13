package dao;

import java.sql.SQLException;
import java.util.List;

/** Contrato de materias del alumno e historial académico (escala 0-100). */
public interface IAcademicoDAO {
    double MINIMA = 70.0;   // calificación mínima aprobatoria

    /** id_historial, materia, semestre, créditos, calificación, estatus */
    List<Object[]> historial(String matricula) throws SQLException;
    void asignar(String matricula, int idMateria, Integer idGrupo, Double cal) throws SQLException;
    void actualizarCalificacion(int idHistorial, String matricula, Double cal) throws SQLException;
    void quitar(int idHistorial, String matricula, String materia) throws SQLException;
    /** promedio, créditos aprobados, total, aprobadas, reprobadas, cursando */
    Object[] resumen(String matricula) throws SQLException;
}
