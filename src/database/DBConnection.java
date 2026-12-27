package src.database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class DBConnection {
    private static final String URL =
         "jdbc:oracle:thin:@//100.67.98.113:1521/freepdb1";
    private static final String USERNAME = "system";
    private static final String PASSWORD = "SYS";
    public static Connection getConnection() {
        try {
            Connection con = DriverManager.getConnection(
                URL, USERNAME, PASSWORD
            );
            System.out.println("Database connected successfully!");
            return con;
        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
            return null;
        }
    }
}