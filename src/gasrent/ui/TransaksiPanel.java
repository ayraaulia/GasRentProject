package gasrent.ui;

import gasrent.dao.TransaksiDAO;
import gasrent.model.BayarEWallet;
import gasrent.model.BayarTransfer;
import gasrent.model.BayarTunai;
import gasrent.model.Pembayaran;
import gasrent.model.Transaksi;
import gasrent.model.User;
import gasrent.thread.RentalMonitor;
import gasrent.util.Util;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

// GUI: rental aktif (countdown real-time, kembalikan, bayar) dan riwayat transaksi (cetak struk)
public class TransaksiPanel extends JPanel {
    private static final int KOLOM_STATUS = 6;

    private final User user;
    private final TransaksiDAO dao = new TransaksiDAO();
    private final RentalMonitor monitor;

    private final DefaultTableModel modelAktif = Util.modelBaca(
            "Kendaraan", "Mulai", "Batas Kembali", "Sisa Waktu", "Jam Terlambat", "Denda Berjalan", "Status");
    private final JTable tabelAktif = Util.tabel(modelAktif);
    private final DefaultTableModel modelRiwayat = Util.modelBaca(
            "Kode", "Kendaraan", "Mulai", "Kembali", "Durasi", "Metode", "Denda", "Total", "Status");
    private final JTable tabelRiwayat = Util.tabel(modelRiwayat);
    private final JComboBox<String> cbStatus = new JComboBox<>(
            new String[] { "Semua", "AKTIF", "TERLAMBAT", "SELESAI" });
    private final JLabel lblInfo = new JLabel(" ");
    private List<Transaksi> semua = new ArrayList<>();
    private List<Transaksi> aktif = new ArrayList<>();
    private List<Transaksi> tampilRiwayat = new ArrayList<>();

    private final Runnable berubah;

    public TransaksiPanel(User user, Runnable berubah) {
        this.berubah = berubah;
        this.user = user;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        // ---- bagian atas: rental aktif ----
        JPanel atas = new JPanel(new BorderLayout(6, 6));
        atas.setBorder(BorderFactory.createTitledBorder("Rental Aktif"));
        atas.add(lblInfo, BorderLayout.NORTH);
        atas.add(new JScrollPane(tabelAktif), BorderLayout.CENTER);
        JPanel tombolAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnKembali = new JButton("Kembalikan Kendaraan");
        JButton btnMuat = new JButton("Muat Ulang");
        tombolAtas.add(btnKembali);
        tombolAtas.add(btnMuat);
        javax.swing.JCheckBox demo = new javax.swing.JCheckBox("Mode demo (1 detik = 1 jam)", Util.isDemo());
        demo.addActionListener(e -> {
            Util.setDemo(demo.isSelected());
            refresh();
        });
        tombolAtas.add(demo);
        atas.add(tombolAtas, BorderLayout.SOUTH);
        tabelAktif.getColumnModel().getColumn(0).setPreferredWidth(280);
        tabelAktif.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabelAktif.getColumnModel().getColumn(2).setPreferredWidth(150);
        tabelAktif.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih,
                    boolean fokus, int baris, int kolom) {
                Component c = super.getTableCellRendererComponent(t, nilai, dipilih, fokus, baris, kolom);
                if (!dipilih) {
                    boolean terlambat = "TERLAMBAT".equals(t.getValueAt(baris, KOLOM_STATUS));
                    c.setForeground(terlambat ? Util.MERAH : t.getForeground());
                }
                return c;
            }
        });

        // ---- bagian bawah: riwayat ----
        JPanel bawah = new JPanel(new BorderLayout(6, 6));
        bawah.setBorder(BorderFactory.createTitledBorder("Riwayat Transaksi"));
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnStruk = new JButton("Cetak Struk");
        filter.add(new JLabel("Status:"));
        filter.add(cbStatus);
        filter.add(btnStruk);
        bawah.add(filter, BorderLayout.NORTH);
        bawah.add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);
        Util.warnaiStatus(tabelRiwayat, 8);
        tabelRiwayat.getColumnModel().getColumn(1).setPreferredWidth(220);
        tabelRiwayat.getColumnModel().getColumn(2).setPreferredWidth(150);
        tabelRiwayat.getColumnModel().getColumn(3).setPreferredWidth(150);

        JSplitPane pembagi = new JSplitPane(JSplitPane.VERTICAL_SPLIT, atas, bawah);
        pembagi.setResizeWeight(0.5);
        add(pembagi, BorderLayout.CENTER);

        btnKembali.addActionListener(e -> kembalikan());
        btnMuat.addActionListener(e -> refresh());
        btnStruk.addActionListener(e -> cetakStrukDariRiwayat());
        cbStatus.addActionListener(e -> terapkanRiwayat());

        monitor = new RentalMonitor(this::onTick, this::onTerlambat);
        monitor.start();
    }

    /** Menghentikan thread RentalMonitor (dipanggil saat logout atau jendela ditutup). */
    public void berhenti() {
        monitor.stop();
    }

    public void refresh() {
        try {
            semua = user.isAdmin() ? dao.getSemua() : dao.getByUser(user.getId());
        } catch (SQLException e) {
            Util.dbError(this, e);
            return;
        }
        aktif = new ArrayList<>();
        for (Transaksi t : semua) {
            if (t.getStatus() != Transaksi.Status.SELESAI) {
                aktif.add(t);
            }
        }
        modelAktif.setRowCount(0);
        for (Transaksi t : aktif) {
            modelAktif.addRow(new Object[] { t.getKendaraan() + " (" + t.getKendaraan().getJenis() + ")",
                    Util.waktu(t.getWaktuMulai()), Util.waktu(t.getBatasKembaliNyata()), "", "", "", "" });
        }
        monitor.setDaftar(aktif);
        onTick();
        lblInfo.setForeground(UIManager.getColor("Label.foreground"));
        lblInfo.setText(aktif.isEmpty() ? "Tidak ada rental aktif."
                : aktif.size() + " rental aktif. Sisa waktu dan denda diperbarui otomatis setiap detik.");
        terapkanRiwayat();
    }

    private void terapkanRiwayat() {
        String status = (String) cbStatus.getSelectedItem();
        modelRiwayat.setRowCount(0);
        tampilRiwayat = new ArrayList<>();
        for (Transaksi t : semua) {
            if (!"Semua".equals(status) && !t.getStatus().name().equals(status)) {
                continue;
            }
            tampilRiwayat.add(t);
            boolean selesai = t.getStatus() == Transaksi.Status.SELESAI;
            modelRiwayat.addRow(new Object[] { t.getKode(), t.getKendaraan().toString(),
                    Util.waktu(t.getWaktuMulai()), Util.waktu(t.getWaktuKembali()), t.getDurasiHari() + " hari",
                    selesai ? t.getMetode() : "-", selesai ? Util.rupiah(t.getDenda()) : "-",
                    selesai ? Util.rupiah(t.getTotalBiaya()) : "-", t.getStatus().name() });
        }
    }

    // ---------- dipanggil RentalMonitor lewat invokeLater (jalan di Event Dispatch Thread) ----------

    private void onTick() {
        LocalDateTime sekarang = LocalDateTime.now();
        for (int i = 0; i < aktif.size() && i < modelAktif.getRowCount(); i++) {
            Transaksi t = aktif.get(i);
            long sisa = t.sisaDetik(sekarang);
            modelAktif.setValueAt(sisa >= 0 ? Util.durasi(sisa) : "Waktu habis", i, 3);
            modelAktif.setValueAt(t.jamTerlambat(sekarang) + " jam", i, 4);
            modelAktif.setValueAt(Util.rupiah(t.dendaBerjalan(sekarang)), i, 5);
            modelAktif.setValueAt(t.getStatus().name(), i, KOLOM_STATUS);
        }
    }

    private void onTerlambat(Transaksi t) {
        lblInfo.setText("PERINGATAN: " + t.getKendaraan() + " melewati batas waktu. Denda mulai dihitung otomatis.");
        lblInfo.setForeground(Util.MERAH);
        terapkanRiwayat();
    }

    // ---------- pengembalian dan pembayaran ----------

    private void kembalikan() {
        int baris = tabelAktif.getSelectedRow();
        if (baris < 0 || baris >= aktif.size()) {
            Util.info(this, "Pilih dulu rental yang ingin dikembalikan.");
            return;
        }
        Transaksi t = aktif.get(baris);
        LocalDateTime sekarang = LocalDateTime.now();

        String rincian = "Kendaraan   : " + t.getKendaraan() + "\n"
                + "Biaya sewa  : " + Util.rupiah(t.getBiayaSewa()) + "\n"
                + "Terlambat   : " + t.jamTerlambat(sekarang) + " jam\n"
                + "Denda       : " + Util.rupiah(t.dendaBerjalan(sekarang)) + "\n"
                + "TOTAL BAYAR : " + Util.rupiah(t.hitungTotal(sekarang));
        JTextArea area = new JTextArea(rincian);
        area.setEditable(false);
        area.setOpaque(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        // INTERFACE + POLYMORPHISM: tiga metode bayar berbeda diperlakukan sebagai tipe Pembayaran
        JComboBox<Pembayaran> cbMetode = new JComboBox<>(
                new Pembayaran[] { new BayarTunai(), new BayarTransfer(), new BayarEWallet() });
        cbMetode.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object nilai, int indeks,
                    boolean dipilih, boolean fokus) {
                return super.getListCellRendererComponent(list, ((Pembayaran) nilai).getNama(), indeks, dipilih,
                        fokus);
            }
        });
        for (int i = 0; i < cbMetode.getItemCount(); i++) {
            if (cbMetode.getItemAt(i).getNama().equals(t.getMetode())) cbMetode.setSelectedIndex(i);
        }
        JPanel metode = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        metode.add(new JLabel("Metode pembayaran:"));
        metode.add(cbMetode);
        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.add(area, BorderLayout.CENTER);
        isi.add(metode, BorderLayout.SOUTH);

        Object[] opsi = { "Bayar", "Batal" };
        int pilihan = JOptionPane.showOptionDialog(this, isi, "Pengembalian Kendaraan",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opsi, opsi[0]);
        if (pilihan != 0) {
            return;
        }
        try {
            String pesan = t.bayar((Pembayaran) cbMetode.getSelectedItem(), sekarang);
            dao.selesaikan(t);
            berubah.run();
            int cetak = JOptionPane.showConfirmDialog(this, pesan + "\n\nTampilkan struk?",
                    "Pembayaran Berhasil", JOptionPane.YES_NO_OPTION);
            if (cetak == JOptionPane.YES_OPTION) {
                tampilkanStruk(t);
            }
        } catch (SQLException e) {
            Util.dbError(this, e);
            refresh();
        }
    }

    // ---------- struk ----------

    private void cetakStrukDariRiwayat() {
        int baris = tabelRiwayat.getSelectedRow();
        if (baris < 0 || baris >= tampilRiwayat.size()) {
            Util.info(this, "Pilih dulu transaksi yang ingin dicetak.");
            return;
        }
        Transaksi t = tampilRiwayat.get(baris);
        if (t.getStatus() != Transaksi.Status.SELESAI) {
            Util.error(this, "Struk hanya bisa dicetak untuk transaksi yang sudah selesai.");
            return;
        }
        tampilkanStruk(t);
    }

    /** Menampilkan struk di jendela, dengan pilihan Cetak (printer) atau Simpan ke file .txt. */
    private void tampilkanStruk(Transaksi t) {
        JTextArea area = new JTextArea(t.buatStruk(), 20, 44);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        Object[] opsi = { "Cetak", "Simpan .txt", "Tutup" };
        int pilihan = JOptionPane.showOptionDialog(this, new JScrollPane(area), "Struk " + t.getKode(),
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opsi, opsi[2]);
        if (pilihan == 0) {
            try {
                area.print();
            } catch (PrinterException e) {
                Util.error(this, "Gagal mencetak: " + e.getMessage());
            }
        } else if (pilihan == 1) {
            JFileChooser pemilih = new JFileChooser();
            pemilih.setSelectedFile(new File("STRUK-" + t.getKode() + ".txt"));
            if (pemilih.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    Files.write(pemilih.getSelectedFile().toPath(), area.getText().getBytes(StandardCharsets.UTF_8));
                    Util.info(this, "Struk tersimpan di:\n" + pemilih.getSelectedFile().getAbsolutePath());
                } catch (IOException e) {
                    Util.error(this, "Gagal menyimpan struk: " + e.getMessage());
                }
            }
        }
    }
}
