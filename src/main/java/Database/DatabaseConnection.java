package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class DatabaseConnection {

    // Configuración de la base de datos - CAMBIA ESTOS VALORES SEGÚN TU CONFIGURACIÓN
    private static final String URL = "jdbc:postgresql://localhost:5432/agenda_contactos";
    private static final String USER = "postgres";
    private static final String PASSWORD = "2005";

    private static Connection connection = null;


    public static Connection getConnection() {
        try {
            // Cargar el driver de PostgreSQL
            Class.forName("org.postgresql.Driver");

            // Establecer la conexión
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Conexión exitosa a la base de datos");
            }

            return connection;

        } catch (ClassNotFoundException e) {
            System.err.println("❌ Error: No se encontró el driver de PostgreSQL");
            System.err.println("Asegúrate de tener el archivo postgresql-XX.X.X.jar en tu proyecto");
            e.printStackTrace();
            return null;

        } catch (SQLException e) {
            System.err.println("❌ Error al conectar con la base de datos");
            System.err.println("Verifica que PostgreSQL esté ejecutándose y las credenciales sean correctas");
            e.printStackTrace();
            return null;
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔒 Conexión cerrada");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al cerrar la conexión");
            e.printStackTrace();
        }
    }


    public static boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }


    public static void testConnection() {
        Connection conn = getConnection();
        if (conn != null) {
            System.out.println("✅ Test de conexión exitoso");
            System.out.println("Base de datos: " + URL);
        } else {
            System.out.println("❌ Test de conexión fallido");
        }
    }
}