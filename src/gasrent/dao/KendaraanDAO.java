package gasrent.dao;

import gasrent.model.Kendaraan;
import gasrent.model.KendaraanFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class KendaraanDAO {

    private Kendaraan map(ResultSet rs) throws SQLException {
        return KendaraanFactory.buat(
                rs.getInt("id"),
                rs.getString("jenis"),
                rs.getString("plat"),
                rs.getString("merk"),
                rs.getDouble("tarif_harian"),
                Kendaraan.Status.valueOf(rs.getString("status")));
    }

    public List<Kendaraan> getAll() throws SQLException {
        return ambil("SELECT * FROM kendaraan ORDER BY jenis, plat", null);
    }

    public List<Kendaraan> getByStatus(Kendaraan.Status status) throws SQLException {
        return ambil("SELECT * FROM kendaraan WHERE status = ? ORDER BY jenis, plat", status.name());
    }

    private List<Kendaraan> ambil(String sql, String parameter) throws SQLException {
        List<Kendaraan> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            if (parameter != null) {
                ps.setString(1, parameter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    /** Mengecek apakah plat sudah dipakai kendaraan lain (abaikan kendaraan dengan id = kecualiId). */
    public boolean platExists(String plat, int kecualiId) throws SQLException {
        String sql = "SELECT 1 FROM kendaraan WHERE plat = ? AND id <> ?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, plat);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insert(Kendaraan k) throws SQLException {
        String sql = "INSERT INTO kendaraan (plat, merk, jenis, tarif_harian, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getPlat());
            ps.setString(2, k.getMerk());
            ps.setString(3, k.getJenis());
            ps.setDouble(4, k.getTarifDasar());
            ps.setString(5, k.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    k.setId(keys.getInt(1));
                }
            }
        }
    }

    public void update(Kendaraan k) throws SQLException {
        String sql = "UPDATE kendaraan SET plat = ?, merk = ?, jenis = ?, tarif_harian = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getPlat());
            ps.setString(2, k.getMerk());
            ps.setString(3, k.getJenis());
            ps.setDouble(4, k.getTarifDasar());
            ps.setInt(5, k.getId());
            ps.executeUpdate();
        }
    }

    public void updateStatus(int id, Kendaraan.Status status) throws SQLException {
        String sql = "UPDATE kendaraan SET status = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public boolean punyaTransaksi(int id) throws SQLException {
        String sql = "SELECT 1 FROM transaksi WHERE kendaraan_id = ? LIMIT 1";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM kendaraan WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
