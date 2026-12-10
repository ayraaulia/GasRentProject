package gasrent.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Fungsi bantu tampilan yang dipakai bersama oleh semua panel. */
final class UiUtil {
    static final Color HIJAU = new Color(0x1B7F3B);
    static final Color ORANYE = new Color(0xD84315);
    static final Color MERAH = new Color(0xC62828);
    static final Color BRAND = new Color(0xE65100);

    private UiUtil() {
    }

    /** Model tabel yang selnya tidak bisa diedit. */
    static DefaultTableModel modelBaca(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
    }

    static JTable tabel(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(28);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setFont(t.getTableHeader().getFont().deriveFont(Font.BOLD));
        return t;
    }

    /** Mewarnai kolom status: hijau (tersedia/selesai), oranye (disewa/aktif), merah (maintenance/terlambat). */
    static void warnaiStatus(JTable tabel, int kolom) {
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
    static void pasangIkonJenis(JTable tabel, int kolom) {
        tabel.setRowHeight(46);
        tabel.getColumnModel().getColumn(kolom).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih,
                    boolean fokus, int baris, int kol) {
                Component c = super.getTableCellRendererComponent(t, nilai, dipilih, fokus, baris, kol);
                setIcon(Gambar.ikonJenis(String.valueOf(nilai), 64, 36));
                setIconTextGap(10);
                return c;
            }
        });
    }

    static void error(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "GasRent", JOptionPane.INFORMATION_MESSAGE);
    }

    static void dbError(Component induk, SQLException e) {
        error(induk, "Gagal mengakses database.\nPastikan MySQL di XAMPP sudah berjalan "
                + "dan database 'gasrent' sudah diimport.\n\nDetail: " + e.getMessage());
    }
}
