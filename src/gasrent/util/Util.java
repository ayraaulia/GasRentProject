package gasrent.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;
import java.io.File;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Kumpulan fungsi bantu: hash password, waktu simulasi, format tampilan, gambar, dan komponen tabel. */
public final class Util {
    public static final Color HIJAU = new Color(0x1B7F3B);
    public static final Color ORANYE = new Color(0xD84315);
    public static final Color MERAH = new Color(0xC62828);
    public static final Color BRAND = new Color(0xE65100);

    private Util() {
    }

    // ================= PASSWORD =================

    /** Hash SHA-256: password tidak disimpan sebagai teks biasa. */
    public static String hash(String teks) {
        try {
            byte[] hasil = MessageDigest.getInstance("SHA-256").digest(teks.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hasil) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    // ================= WAKTU SIMULASI =================
    // Mode normal: 1 detik nyata = 1 detik sewa.
    // Mode demo  : 1 detik nyata = 1 jam sewa (agar countdown dan denda bisa dilihat saat presentasi).

    private static volatile boolean demo = true;

    public static boolean isDemo() {
        return demo;
    }

    public static void setDemo(boolean nilai) {
        demo = nilai;
    }

    private static long faktor() {
        return demo ? 3600 : 1;
    }

    /** Detik waktu sewa (simulasi) yang sudah berlalu sejak waktu mulai. */
    public static long detikBerlalu(LocalDateTime mulai, LocalDateTime sekarang) {
        return Duration.between(mulai, sekarang).toMillis() * faktor() / 1000;
    }

    /** Waktu nyata saat batas pengembalian tercapai. */
    public static LocalDateTime batasNyata(LocalDateTime mulai, int durasiJam) {
        return mulai.plusSeconds(durasiJam * 3600L / faktor());
    }

    // ================= FORMAT =================

    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final DecimalFormat RUPIAH;

    static {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols();
        simbol.setGroupingSeparator('.');
        simbol.setDecimalSeparator(',');
        RUPIAH = new DecimalFormat("#,##0", simbol);
    }

    public static synchronized String rupiah(double nilai) {
        return "Rp " + RUPIAH.format(Math.round(nilai));
    }

    public static String waktu(LocalDateTime t) {
        return t == null ? "-" : t.format(WAKTU);
    }

    /** Contoh: "1 hari 05:30:00". */
    public static String durasi(long detik) {
        return String.format("%d hari %02d:%02d:%02d", detik / 86400, (detik % 86400) / 3600,
                (detik % 3600) / 60, detik % 60);
    }

    // ================= GAMBAR (folder assets/) =================

    private static final Map<String, Image> ASLI = new HashMap<>();
    private static final Map<String, ImageIcon> IKON = new HashMap<>();

    /** Memuat assets/nama. Hasilnya null bila file tidak ada (aplikasi tetap berjalan tanpa gambar). */
    public static synchronized Image muatGambar(String nama) {
        if (ASLI.containsKey(nama)) {
            return ASLI.get(nama);
        }
        Image gambar = null;
        File file = new File("assets", nama);
        if (file.isFile()) {
            gambar = new ImageIcon(file.getPath()).getImage();
        } else {
            URL url = Util.class.getResource("/assets/" + nama);
            if (url != null) {
                gambar = new ImageIcon(url).getImage();
            }
        }
        ASLI.put(nama, gambar);
        return gambar;
    }

    /** Ikon yang diskalakan agar muat di kotak lebar x tinggi dengan proporsi tetap. */
    public static synchronized ImageIcon ikon(String nama, int lebar, int tinggi) {
        String kunci = nama + "@" + lebar + "x" + tinggi;
        if (IKON.containsKey(kunci)) {
            return IKON.get(kunci);
        }
        ImageIcon hasil = null;
        Image asli = muatGambar(nama);
        if (asli != null && asli.getWidth(null) > 0 && asli.getHeight(null) > 0) {
            double skala = Math.min((double) lebar / asli.getWidth(null), (double) tinggi / asli.getHeight(null));
            int w = Math.max(1, (int) Math.round(asli.getWidth(null) * skala));
            int h = Math.max(1, (int) Math.round(asli.getHeight(null) * skala));
            hasil = new ImageIcon(asli.getScaledInstance(w, h, Image.SCALE_SMOOTH));
        }
        IKON.put(kunci, hasil);
        return hasil;
    }

    public static ImageIcon ikonJenis(String jenis, int lebar, int tinggi) {
        switch (jenis) {
            case "MOTOR":
                return ikon("motor.png", lebar, tinggi);
            case "MOBIL":
                return ikon("mobil.png", lebar, tinggi);
            case "VAN":
                return ikon("van.png", lebar, tinggi);
            default:
                return null;
        }
    }

    // ================= KOMPONEN SWING =================

    /** Model tabel yang selnya tidak bisa diedit. */
    public static DefaultTableModel modelBaca(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
    }

    public static JTable tabel(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(28);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setFont(t.getTableHeader().getFont().deriveFont(Font.BOLD));
        return t;
    }

    /** Warna kolom status: hijau (tersedia/selesai), oranye (disewa/aktif), merah (maintenance/terlambat). */
    public static void warnaiStatus(JTable tabel, int kolom) {
        tabel.getColumnModel().getColumn(kolom).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih,
                    boolean fokus, int baris, int kol) {
                Component c = super.getTableCellRendererComponent(t, nilai, dipilih, fokus, baris, kol);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(getFont().deriveFont(Font.BOLD));
                if (!dipilih) {
                    String s = String.valueOf(nilai);
                    if ("TERSEDIA".equals(s) || "SELESAI".equals(s)) {
                        c.setForeground(HIJAU);
                    } else if ("DISEWA".equals(s) || "AKTIF".equals(s)) {
                        c.setForeground(ORANYE);
                    } else {
                        c.setForeground(MERAH);
                    }
                }
                return c;
            }
        });
    }

    /** Menampilkan gambar kendaraan (motor/mobil/van) di samping teks pada kolom jenis. */
    public static void pasangIkonJenis(JTable tabel, int kolom) {
        tabel.setRowHeight(46);
        tabel.getColumnModel().getColumn(kolom).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih,
                    boolean fokus, int baris, int kol) {
                Component c = super.getTableCellRendererComponent(t, nilai, dipilih, fokus, baris, kol);
                setIcon(ikonJenis(String.valueOf(nilai), 64, 36));
                setIconTextGap(10);
                return c;
            }
        });
    }

    public static void error(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "GasRent", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void dbError(Component induk, SQLException e) {
        error(induk, "Gagal mengakses database.\nPastikan MySQL di XAMPP sudah berjalan "
                + "dan database 'gasrent' sudah diimport.\n\nDetail: " + e.getMessage());
    }
}
