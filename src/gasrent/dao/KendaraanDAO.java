package gasrent.dao;

import gasrent.model.Kendaraan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// JDBC: CRUD tabel kendaraan
public class KendaraanDAO {

    private Kendaraan map(ResultSet rs) throws SQLException {
        // POLYMORPHISM: hasilnya disimpan sebagai tipe induk Kendaraan (isinya Motor/Mobil/Van)
        return Kendaraan.buat(rs.getInt("id"), rs.getString("jenis"), rs.getString("plat"),
                rs.getString("merk"), rs.getDouble("tarif_harian"),
                Kendaraan.Status.valueOf(rs.getString("status")));
    }

    public List<Kendaraan> getAll() throws SQLException {
        List<Kendaraan> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM kendaraan ORDER BY jenis, plat");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(map(rs));
            }
        }
        return hasil;
    }

    public boolean platExists(String plat, int kecualiId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT 1 FROM kendaraan WHERE plat = ? AND id <> ?")) {
            ps.setString(1, plat);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void tambah(Kendaraan k) throws SQLException {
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

    public void ubah(Kendaraan k) throws SQLException {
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

    public void ubahStatus(int id, Kendaraan.Status status) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("UPDATE kendaraan SET status = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public boolean punyaTransaksi(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT 1 FROM transaksi WHERE kendaraan_id = ? LIMIT 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void hapus(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM kendaraan WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
