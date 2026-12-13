package dao;

import java.sql.SQLException;
import java.util.List;
import modelo.Modelos.Carrera;
import modelo.Modelos.Grupo;
import modelo.Modelos.Materia;

/** Contrato de carreras, grupos y materias. */
public interface ICatalogoDAO {
    List<Carrera> carreras() throws SQLException;
    /** Jefatura solo ve su carrera; control escolar ve todas. */
    List<Carrera> carrerasPermitidas() throws SQLException;
    void agregarCarrera(String clave, String nombre) throws SQLException;
    List<Grupo> grupos(Integer idCarrera, String texto) throws SQLException;
    Grupo obtenerGrupo(int id) throws SQLException;
    void crearGrupo(String nombre, int semestre, int idCarrera) throws SQLException;
    List<Materia> materias(Integer idCarrera) throws SQLException;
    void crearMateria(String nombre, int semestre, int creditos, int idCarrera) throws SQLException;
}
