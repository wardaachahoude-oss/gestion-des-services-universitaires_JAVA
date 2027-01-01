package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnexionBD {
    private static final String URL = System.getenv().getOrDefault(
        "GSU_DB_URL",
        "jdbc:mysql://localhost:3306/gestion_services_universitaires?serverTimezone=UTC"
    );
    private static final String USER ="root";
    private static final String PASSWORD = "wardaachahoud12345";

    private ConnexionBD() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
