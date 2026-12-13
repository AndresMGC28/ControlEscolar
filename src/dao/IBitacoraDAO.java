package dao;

import java.sql.SQLException;
import java.util.List;

/** Contrato de la bitácora (quién hizo qué y cuándo). */
public interface IBitacoraDAO {
    void registrar(String accion, String descripcion);
    /** usuario, rol, acción, detalle, fecha, hora. */
    List<Object[]> listarBitacora() throws SQLException;
}
