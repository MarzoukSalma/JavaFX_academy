package ma.examen.util; // Correction pour respecter l'architecture imposée

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // URL mise à jour pour correspondre au script SQL
    private static final String URL = "jdbc:mysql://localhost:3306/gestion_examen";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static Connection connection;

    private DBConnection() { } // Constructeur privé pour empêcher l'instanciation

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Chargement explicite du driver (sécurité pour l'examen)
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver MySQL introuvable", e);
            }
        }
        return connection;
    }
}