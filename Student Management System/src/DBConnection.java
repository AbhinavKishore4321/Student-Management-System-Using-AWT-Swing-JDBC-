import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection.java
 * Handles MySQL database connection using JDBC.
 * Uses Singleton-style static method so we reuse connection logic cleanly.
 */
public class DBConnection {

    // ── Database credentials ── change these to match your MySQL setup ──
    private static final String URL      = "jdbc:mysql://localhost:3306/student_db";
    private static final String USER     = "root";   // your MySQL username
    private static final String PASSWORD = "oracle";        // your MySQL password

    /**
     * Returns a new Connection to the student_db database.
     * The caller is responsible for closing this connection.
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Load the MySQL JDBC driver (required for older JDBC versions)
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. " +
                    "Please add mysql-connector-j-x.x.x.jar to your classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
