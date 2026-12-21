package gasrent.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// JDBC: koneksi ke database gasrent (MySQL/MariaDB dari XAMPP)
public class DatabaseConnection {
    private static final String URL =
    "jdbc:mariadb://localhost:3306/gasrent";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // sesuaikan dengan password MySQL kamu

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
