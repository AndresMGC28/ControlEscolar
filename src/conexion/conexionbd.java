package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton: una sola instancia (y una sola conexión) a MySQL para toda la aplicación.
 * Ajusta USUARIO y CLAVE según tu instalación.
 */
public final class conexionbd {

    private static final String HOST = "localhost";
    private static final String PUERTO = "3306";
    private static final String BD = "control_escolar_tesco";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";          // <-- tu contraseña de MySQL

    private static conexionbd instancia;
    private Connection conexion;

    private conexionbd() {
        Runtime.getRuntime().addShutdownHook(new Thread(this::cerrar));
    }

    public static synchronized conexionbd getInstancia() {
        if (instancia == null) instancia = new conexionbd();
        return instancia;
    }

    /** Devuelve la conexión compartida; se reconecta sola si se perdió. NO la cierres en quien la use. */
    public synchronized Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed() || !conexion.isValid(2)) {
            String url = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BD
                    + "?useSSL=false&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=America/Mexico_City&characterEncoding=UTF-8";
            conexion = DriverManager.getConnection(url, USUARIO, CLAVE);
        }
        return conexion;
    }

    public synchronized void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) conexion.close();
        } catch (SQLException ignorada) {
            // al cerrar no hay nada más que hacer
        }
        conexion = null;
    }
}
