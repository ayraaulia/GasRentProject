package gasrent.dao;

import gasrent.model.Admin;
import gasrent.model.Customer;
import gasrent.model.User;
import gasrent.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    /** Mengembalikan Admin atau Customer sesuai role, atau null bila username/password salah. */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, role FROM users WHERE username = ? AND password = ?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                int id = rs.getInt("id");
                String nama = rs.getString("username");
                if (User.Role.valueOf(rs.getString("role")) == User.Role.ADMIN) {
                    return new Admin(id, nama);
                }
                return new Customer(id, nama);
            }
        }
    }

    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Mendaftarkan Customer baru. Mengembalikan false bila username sudah dipakai. */
    public boolean register(String username, String password) throws SQLException {
        if (usernameExists(username)) {
            return false;
        }
        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, 'CUSTOMER')";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            return ps.executeUpdate() == 1;
        }
    }
}
