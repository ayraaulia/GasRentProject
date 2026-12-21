package gasrent.dao;

import gasrent.model.Kendaraan;
import gasrent.model.Transaksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

// JDBC: tabel transaksi
public class TransaksiDAO {

    private static final String SELECT_DASAR =
            "SELECT t.id, t.user_id, t.kendaraan_id, t.waktu_mulai, t.durasi_jam, t.waktu_kembali, "
            + "t.biaya_sewa, t.denda, t.total_biaya, t.metode, t.status, COALESCE(t.nama_penyewa, u.username) AS username, "
            + "k.plat, k.merk, k.jenis, k.tarif_harian, k.status AS k_status "
            + "FROM transaksi t JOIN users u ON u.id = t.user_id "
            + "JOIN kendaraan k ON k.id = t.kendaraan_id ";

    private Transaksi map(ResultSet rs) throws SQLException {
        Kendaraan k = Kendaraan.buat(rs.getInt("kendaraan_id"), rs.getString("jenis"), rs.getString("plat"),
                rs.getString("merk"), rs.getDouble("tarif_harian"),
                Kendaraan.Status.valueOf(rs.getString("k_status")));
        Timestamp kembali = rs.getTimestamp("waktu_kembali");
        return new Transaksi(rs.getInt("id"), rs.getInt("user_id"), rs.getString("username"), k,
                rs.getInt("durasi_jam") / 24, rs.getTimestamp("waktu_mulai").toLocalDateTime(),
                kembali == null ? null : kembali.toLocalDateTime(),
                rs.getDouble("biaya_sewa"), rs.getDouble("denda"), rs.getDouble("total_biaya"),
                rs.getString("metode"), Transaksi.Status.valueOf(rs.getString("status")));
    }

    /**
     * Memulai sewa dalam satu transaksi database: kendaraan menjadi DISEWA hanya jika masih TERSEDIA,
     * lalu transaksi disimpan. Mengembalikan null bila kendaraan ternyata sudah tidak tersedia.
     */
    public Transaksi mulaiSewa(int userId, String namaCustomer, Kendaraan kendaraan, int hari,
            String metode) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement kunci = c.prepareStatement(
                        "UPDATE kendaraan SET status = 'DISEWA' WHERE id = ? AND status = 'TERSEDIA'")) {
                    kunci.setInt(1, kendaraan.getId());
                    if (kunci.executeUpdate() == 0) {
                        c.rollback();
                        return null;
                    }
                }
                LocalDateTime mulai = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
                Transaksi t = Transaksi.baru(userId, namaCustomer, kendaraan, hari, mulai);
                String sql = "INSERT INTO transaksi (user_id, kendaraan_id, waktu_mulai, durasi_jam, biaya_sewa, status, nama_penyewa, metode) "
                        + "VALUES (?, ?, ?, ?, ?, 'AKTIF', ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, kendaraan.getId());
                    ps.setTimestamp(3, Timestamp.valueOf(mulai));
                    ps.setInt(4, t.getDurasiJam());
                    ps.setDouble(5, t.getBiayaSewa());
                    ps.setString(6, namaCustomer);
                    ps.setString(7, metode);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            t.setId(keys.getInt(1));
                        }
                    }
                }
                c.commit();
                kendaraan.setStatus(Kendaraan.Status.DISEWA);
                return t;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Semua transaksi milik satu customer, terbaru di atas. */
    public List<Transaksi> getByUser(int userId) throws SQLException {
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(SELECT_DASAR + "WHERE t.user_id = ? ORDER BY t.waktu_mulai DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    /** Dipakai RentalMonitor. Hanya mengubah transaksi yang masih AKTIF agar tidak menimpa SELESAI. */
    public void tandaiTerlambat(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "UPDATE transaksi SET status = 'TERLAMBAT' WHERE id = ? AND status = 'AKTIF'")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Menyimpan pengembalian: transaksi SELESAI dan kendaraan TERSEDIA (satu transaksi database). */
    public void selesaikan(Transaksi t) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement a = c.prepareStatement(
                    "UPDATE transaksi SET waktu_kembali = ?, denda = ?, total_biaya = ?, metode = ?, status = 'SELESAI' "
                            + "WHERE id = ? AND status IN ('AKTIF', 'TERLAMBAT')");
                    PreparedStatement b = c.prepareStatement("UPDATE kendaraan SET status = 'TERSEDIA' WHERE id = ?")) {
                a.setTimestamp(1, Timestamp.valueOf(t.getWaktuKembali().truncatedTo(ChronoUnit.MILLIS)));
                a.setDouble(2, t.getDenda());
                a.setDouble(3, t.getTotalBiaya());
                a.setString(4, t.getMetode());
                a.setInt(5, t.getId());
                if (a.executeUpdate() == 0) {
                    throw new SQLException("Transaksi sudah selesai atau tidak ditemukan.");
                }
                b.setInt(1, t.getKendaraan().getId());
                b.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Transaksi SELESAI sejak waktu tertentu (null = semua). Dipakai laporan Admin. */
    public List<Transaksi> getSelesai(LocalDateTime dari) throws SQLException {
        String sql = SELECT_DASAR + "WHERE t.status = 'SELESAI'"
                + (dari != null ? " AND t.waktu_kembali >= ?" : "") + " ORDER BY t.waktu_kembali DESC";
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            if (dari != null) {
                ps.setTimestamp(1, Timestamp.valueOf(dari));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    /** Menambah kolom nama penyewa pada database lama (data tidak dihapus). */
    public void siapkanKolom() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                Statement s = c.createStatement()) {
            s.execute("ALTER TABLE transaksi ADD COLUMN IF NOT EXISTS nama_penyewa VARCHAR(80) NULL");
        }
    }

    /** Semua transaksi (Admin). */
    public List<Transaksi> getSemua() throws SQLException {
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(SELECT_DASAR + "ORDER BY t.waktu_mulai DESC");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(map(rs));
            }
        }
        return hasil;
    }
}
