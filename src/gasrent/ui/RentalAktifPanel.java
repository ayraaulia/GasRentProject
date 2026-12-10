package gasrent.ui;

import gasrent.dao.TransaksiDAO;
import gasrent.model.Transaksi;
import gasrent.model.User;
import gasrent.thread.MonitorListener;
import gasrent.thread.RentalMonitor;
import gasrent.util.Format;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Menampilkan rental yang sedang berjalan beserta countdown dan denda.
 * Panel ini menjadi MonitorListener: RentalMonitor (thread) memanggil onTick() tiap detik.
 */
public class RentalAktifPanel extends JPanel implements Refreshable, MonitorListener {
    private static final int KOLOM_STATUS = 6;

    private final User user;
    private final TransaksiDAO dao = new TransaksiDAO();
    private final RentalMonitor monitor;
    private final DefaultTableModel model = UiUtil.modelBaca(
            "Kendaraan", "Mulai", "Batas Kembali", "Sisa Waktu", "Jam Terlambat", "Denda Berjalan", "Status");
    private final JTable tabel = UiUtil.tabel(model);
    private final JLabel lblInfo = new JLabel(" ");
    private List<Transaksi> daftar = new ArrayList<>();

    public RentalAktifPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(lblInfo, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(300);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnKembali = new JButton("Kembalikan Kendaraan");
        JButton btnMuat = new JButton("Muat Ulang");
        bawah.add(btnKembali);
        bawah.add(btnMuat);
        add(bawah, BorderLayout.SOUTH);

        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih,
                    boolean fokus, int baris, int kolom) {
                Component c = super.getTableCellRendererComponent(t, nilai, dipilih, fokus, baris, kolom);
                if (!dipilih) {
                    boolean terlambat = "TERLAMBAT".equals(t.getValueAt(baris, KOLOM_STATUS));
                    c.setForeground(terlambat ? UiUtil.MERAH : t.getForeground());
                }
                return c;
            }
        });

        btnKembali.addActionListener(e -> kembalikan());
        btnMuat.addActionListener(e -> refresh());

        monitor = new RentalMonitor(this);
        monitor.start();
    }

    /** Menghentikan thread RentalMonitor (dipanggil saat logout atau jendela ditutup). */
    public void berhenti() {
        monitor.stop();
    }

    @Override
    public void refresh() {
        try {
            daftar = dao.getAktifByUser(user.getId());
        } catch (SQLException e) {
            UiUtil.dbError(this, e);
            return;
        }
        model.setRowCount(0);
        for (Transaksi t : daftar) {
            model.addRow(new Object[] {
                    t.getKendaraan() + " (" + t.getKendaraan().getJenis() + ")",
                    Format.waktu(t.getWaktuMulai()),
                    Format.waktu(t.getBatasKembaliNyata()),
                    "", "", "", "" });
        }
        monitor.setDaftar(daftar);
        onTick();
        lblInfo.setText(daftar.isEmpty()
                ? "Tidak ada rental aktif."
                : daftar.size() + " rental aktif. Sisa waktu dan denda diperbarui otomatis setiap detik.");
    }

    // ---------- MonitorListener (dipanggil di Event Dispatch Thread) ----------

    @Override
    public void onTick() {
        LocalDateTime sekarang = LocalDateTime.now();
        for (int i = 0; i < daftar.size() && i < model.getRowCount(); i++) {
            Transaksi t = daftar.get(i);
            long sisa = t.sisaDetik(sekarang);
            model.setValueAt(sisa >= 0 ? Format.durasi(sisa) : "Waktu habis", i, 3);
            model.setValueAt(t.jamTerlambat(sekarang) + " jam", i, 4);
            model.setValueAt(Format.rupiah(t.dendaBerjalan(sekarang)), i, 5);
            model.setValueAt(t.getStatus().name(), i, KOLOM_STATUS);
        }
    }

    @Override
    public void onTerlambat(Transaksi t) {
        lblInfo.setText("PERINGATAN: " + t.getKendaraan() + " melewati batas waktu. Denda mulai dihitung otomatis.");
        lblInfo.setForeground(UiUtil.MERAH);
    }

    // ---------- pengembalian ----------

    private void kembalikan() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= daftar.size()) {
            UiUtil.info(this, "Pilih dulu rental yang ingin dikembalikan.");
            return;
        }
        Transaksi t = daftar.get(baris);
        LocalDateTime sekarang = LocalDateTime.now();
        t.tetapkanWaktuKembali(sekarang);

        int jam = t.jamTerlambat(sekarang);
        String rincian = "Kendaraan      : " + t.getKendaraan() + "\n"
                + "Biaya sewa     : " + Format.rupiah(t.getBiayaSewa()) + "\n"
                + "Terlambat      : " + jam + " jam\n"
                + "Denda          : " + Format.rupiah(t.dendaBerjalan(sekarang)) + "\n"
                + "TOTAL BAYAR    : " + Format.rupiah(t.hitungTotal());
        Object[] opsi = { "Bayar", "Batal" };
        int pilihan = JOptionPane.showOptionDialog(this, rincian, "Pengembalian Kendaraan",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opsi, opsi[0]);
        if (pilihan != 0) {
            t.tetapkanWaktuKembali(null);
            return;
        }
        try {
            if (t.bayar()) {
                dao.selesaikan(t);
            }
        } catch (SQLException e) {
            UiUtil.dbError(this, e);
            refresh();
            return;
        }
        int cetak = JOptionPane.showConfirmDialog(this,
                "Pembayaran berhasil. Total: " + Format.rupiah(t.getTotalBiaya()) + "\nCetak struk?",
                "Pembayaran Berhasil", JOptionPane.YES_NO_OPTION);
        if (cetak == JOptionPane.YES_OPTION) {
            try {
                UiUtil.info(this, "Struk tersimpan di:\n" + t.cetakStruk());
            } catch (IOException e) {
                UiUtil.error(this, "Gagal mencetak struk: " + e.getMessage());
            }
        }
        lblInfo.setForeground(new javax.swing.JLabel().getForeground());
        refresh();
    }
}
