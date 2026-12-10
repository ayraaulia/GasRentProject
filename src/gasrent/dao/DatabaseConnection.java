package gasrent.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Mengelola koneksi JDBC ke database gasrent (MySQL/MariaDB dari XAMPP). */
public final class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/gasrent"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
