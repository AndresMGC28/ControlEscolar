package dao;

import conexion.conexionbd;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Ayudante para ejecutar consultas con parámetros. */
public final class Db {

    private Db() {}

    private static void enlazar(PreparedStatement ps, Object[] p) throws SQLException {
        for (int i = 0; i < p.length; i++) {
            if (p[i] == null) ps.setNull(i + 1, Types.NULL);
            else ps.setObject(i + 1, p[i]);
        }
    }

    public static List<Object[]> consulta(String sql, Object... p) throws SQLException {
        Connection c = conexionbd.getInstancia().getConexion();   // conexión Singleton: no se cierra aquí
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            enlazar(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                int n = rs.getMetaData().getColumnCount();
                List<Object[]> filas = new ArrayList<>();
                while (rs.next()) {
                    Object[] f = new Object[n];
                    for (int i = 0; i < n; i++) f[i] = rs.getObject(i + 1);
                    filas.add(f);
                }
                return filas;
            }
        }
    }

    public static int ejecutar(String sql, Object... p) throws SQLException {
        Connection c = conexionbd.getInstancia().getConexion();   // conexión Singleton: no se cierra aquí
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            enlazar(ps, p);
            return ps.executeUpdate();
        }
    }

    public static Object escalar(String sql, Object... p) throws SQLException {
        List<Object[]> r = consulta(sql, p);
        return r.isEmpty() ? null : r.get(0)[0];
    }

    public static int n(Object o) { return ((Number) o).intValue(); }
}
