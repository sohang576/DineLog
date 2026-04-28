package main.db;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL      = "jdbc:postgresql://localhost:5432/dinelog";
    private static final String USER     = "postgres";
    private static final String PASSWORD = "5576";

    private static Connection connection = null;

    /**
     * Returns a singleton Connection to the dinelog PostgreSQL database.
     * Creates a new connection if one does not already exist or has been closed.
     *
     * @return a live {@link Connection} object
     * @throws SQLException if the connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Explicitly load the PostgreSQL JDBC driver (required for Java < 9 / older setups)
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Database connection established successfully.");
            } catch (ClassNotFoundException e) {
                throw new SQLException("PostgreSQL JDBC Driver not found. " +
                        "Add 'postgresql-<version>.jar' to your classpath.", e);
            }
        }
        return connection;
    }

    /**
     * Closes the singleton connection if it is open.
     * Call this during application shutdown to release database resources.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("Database connection closed.");
                }
            } catch (SQLException e) {
                System.err.println("Failed to close database connection: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }

    /** Prevent instantiation — this is a utility class. */
    private DBConnection() {}
}
