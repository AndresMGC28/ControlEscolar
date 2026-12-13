package dao;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/** Contrato de alta, edición, cambio de grupo y baja de alumnos. */
public interface IAlumnoDAO {
    /** matrícula, nombre, materias en curso */
    List<Object[]> porGrupo(int idGrupo) throws SQLException;
    /** 0 matrícula, 1 nombre, 2 correo, 3 fecha_nac, 4 teléfono, 5 id_carrera, 6 id_grupo, 7 clave carrera, 8 grupo, 9 edad */
    Object[] obtener(String matricula) throws SQLException;
    boolean existe(String matricula) throws SQLException;
    void insertar(String matricula, String nombre, String correo, Date fechaNac, String telefono,
                  int idCarrera, Integer idGrupo) throws SQLException;
    void actualizar(String matricula, String nombre, String correo, Date fechaNac, String telefono,
                    int idCarrera, Integer idGrupo) throws SQLException;
    void mover(String matricula, int idGrupoNuevo, String detalle) throws SQLException;
    void eliminar(String matricula, String nombre) throws SQLException;
}
