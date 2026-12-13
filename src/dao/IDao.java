package dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Patrón Interface: contrato CRUD genérico.
 * (Se agregó "throws SQLException" para que las pantallas puedan mostrar el error real de la base de datos.)
 */
public interface IDao<T> {
    boolean insertar(T entidad) throws SQLException;
    boolean actualizar(T entidad) throws SQLException;
    boolean eliminar(int id) throws SQLException;
    List<T> listar() throws SQLException;
}
