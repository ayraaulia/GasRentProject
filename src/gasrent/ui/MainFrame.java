package gasrent.ui;

import gasrent.dao.*;
import gasrent.model.*;
import gasrent.util.Util;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.Timer;

// GUI: jendela utama (header, kartu statistik, tab)
public class MainFrame extends JFrame {
    private final User user;
    private final TransaksiDAO dao = new TransaksiDAO();
    private final JLabel[] angka = new JLabel[4];
    private final CardLayout halaman = new CardLayout();
    private final JPanel isi = new JPanel(halaman);
    private final KendaraanPanel kendaraan;
    private final TransaksiPanel riwayat;
    private final Timer jam;

    public MainFrame(User user) {
        this.user = user;
        setTitle("Aplikasi Rental Kendaraan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(1000, 660));
        setLocationRelativeTo(null);
        Image ikon = Util.muatGambar("icon.png");
        if (ikon != null) setIconImage(ikon);
        try {
            dao.siapkanKolom();
        } catch (SQLException e) {
            Util.dbError(this, e);
        }

        JPanel header = Tema.kartu(new BorderLayout());
        JPanel merek = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        merek.add(new JLabel(Util.ikon("icon_header.png", 42, 42)));
        JPanel judul = new JPanel(new GridLayout(2, 1));
        judul.add(Tema.label("Rental Kendaraan", Font.BOLD, 18, Tema.TEKS));
        judul.add(Tema.label(user.isAdmin() ? "Panel administrasi" : "Panel pelanggan", Font.PLAIN, 12, Tema.ABU));
        merek.add(judul);
        header.add(merek, BorderLayout.WEST);
        JPanel akun = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 6));
        JLabel waktu = Tema.label("", Font.PLAIN, 13, Tema.ABU);
        DateTimeFormatter format = DateTimeFormatter.ofPattern(
    "EEEE, dd MMM yyyy HH:mm:ss",
    Locale.of("id", "ID")
);
        jam = new Timer(1000, e -> waktu.setText(LocalDateTime.now().format(format)));
        jam.setInitialDelay(0);
        jam.start();
        JButton keluar = new JButton("Keluar");
        akun.add(waktu);
        akun.add(Tema.label(user.getUsername(), Font.BOLD, 14, Tema.TEKS));
        akun.add(keluar);
        header.add(akun, BorderLayout.EAST);

        JPanel kartu = new JPanel(new GridLayout(1, 4, 14, 0));
        String[] nama = { "Total kendaraan", "Tersedia", "Sedang disewa",
                user.isAdmin() ? "Total pendapatan" : "Total pengeluaran" };
        int[] warna = { 0x4F46E5, 0x16A34A, 0xD97706, 0x7C3AED };
        for (int i = 0; i < 4; i++) {
            JPanel k = Tema.kartu(new GridLayout(2, 1));
            angka[i] = Tema.label("0", Font.BOLD, 24, new Color(warna[i]));
            k.add(Tema.label(nama[i], Font.PLAIN, 13, Tema.ABU));
            k.add(angka[i]);
            kartu.add(k);
        }

        riwayat = new TransaksiPanel(user, this::segarkan);
        kendaraan = new KendaraanPanel(user, this::segarkan);
        isi.add(kendaraan, "0");
        isi.add(riwayat, "1");
        List<String> tab = new ArrayList<>(List.of("Kendaraan & Sewa", "Riwayat Transaksi"));
        LaporanPanel laporan = user.isAdmin() ? new LaporanPanel() : null;
        if (laporan != null) {
            isi.add(laporan, "2");
            tab.add("Laporan Pendapatan");
        }
        JPanel menu = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        List<JButton> tombol = new ArrayList<>();
        for (String t : tab) {
            JButton b = new JButton(t);
            int i = tombol.size();
            b.addActionListener(e -> {
                halaman.show(isi, String.valueOf(i));
                pilih(tombol, i);
                segarkan();
                if (i == 2) laporan.refresh();
            });
            tombol.add(b);
            menu.add(b);
        }

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.add(kartu, BorderLayout.NORTH);
        atas.add(menu, BorderLayout.SOUTH);
        JPanel badan = new JPanel(new BorderLayout(0, 12));
        badan.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        badan.add(atas, BorderLayout.NORTH);
        badan.add(isi);
        add(header, BorderLayout.NORTH);
        add(badan);

        Tema.gaya(header);
        Tema.gaya(riwayat);
        if (laporan != null) Tema.gaya(laporan);
        for (JPanel p : new JPanel[] { badan, atas, kartu, menu, isi }) p.setBackground(Tema.LATAR);
        kendaraan.setBackground(Tema.LATAR);
        pilih(tombol, 0);
        segarkan();

        keluar.addActionListener(e -> {
            berhenti();
            dispose();
            new LoginFrame().setVisible(true);
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                berhenti();
            }
        });
    }

    private void pilih(List<JButton> tombol, int aktif) {
        for (int i = 0; i < tombol.size(); i++) {
            Color c = i == aktif ? Tema.UTAMA : Tema.LATAR;
            Tema.tombol(tombol.get(i), Tema.LATAR, i == aktif ? Tema.UTAMA : Tema.ABU, Tema.LATAR);
            tombol.get(i).setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 3, 0, c), BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        }
    }

    /** Memuat ulang tabel dan kartu statistik. */
    private void segarkan() {
        kendaraan.refresh();
        riwayat.refresh();
        try {
            List<Kendaraan> semua = new KendaraanDAO().getAll();
            angka[0].setText(String.valueOf(semua.size()));
            angka[1].setText(String.valueOf(semua.stream().filter(k -> k.getStatus() == Kendaraan.Status.TERSEDIA).count()));
            angka[2].setText(String.valueOf(semua.stream().filter(k -> k.getStatus() == Kendaraan.Status.DISEWA).count()));
            List<Transaksi> t = user.isAdmin() ? dao.getSelesai(null) : dao.getByUser(user.getId());
            angka[3].setText(Util.rupiah(t.stream().mapToDouble(Transaksi::getTotalBiaya).sum()));
        } catch (SQLException e) {
            Util.dbError(this, e);
        }
    }

    private void berhenti() {
        jam.stop();
        riwayat.berhenti();
    }
}
