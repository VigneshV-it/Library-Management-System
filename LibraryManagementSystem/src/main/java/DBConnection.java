import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Handles the JDBC connection to the MySQL database.
 * Centralizing connection logic here means every DAO class
 * reuses the same connection settings instead of duplicating them.
 */
public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/library_db";
    private static final String USER = "root";
    private static final String PASSWORD = "your_mysql_password"; // change before running

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-j to the classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
