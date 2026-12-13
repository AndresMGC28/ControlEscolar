package dao;

import java.sql.SQLException;
import java.util.List;
import modelo.Usuario;

public interface IUsuarioDAO extends IDao<Usuario> {
    boolean login(String correo, String pass) throws SQLException;
    boolean loginAdmin(String correo, String pass) throws SQLException;
    List<Usuario> listarPorRol(String rol) throws SQLException;
    Usuario obtener(int id) throws SQLException;
    boolean existeCorreo(String correo, int exceptoId) throws SQLException;
    void cambiarEstatus(int id, String correo, String estatus) throws SQLException;
}
