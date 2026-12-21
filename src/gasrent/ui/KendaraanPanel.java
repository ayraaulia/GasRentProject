package gasrent.ui;

import gasrent.dao.*;
import gasrent.model.*;
import gasrent.util.Util;
import java.awt.*;
import java.sql.SQLException;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;

// GUI: daftar kendaraan, kelola (Admin), dan form sewa
public class KendaraanPanel extends JPanel {
    private final User user;
    private final Runnable berubah;
    private final KendaraanDAO dao = new KendaraanDAO();
    private final DefaultTableModel model = Util.modelBaca("ID", "Jenis", "Nama", "Plat", "Tarif/Hari", "Status");
    private final JTable tabel = Util.tabel(model);
    private final JTextField cari = new JTextField(20), nama = new JTextField(16);
    private final JComboBox<String> jenis = new JComboBox<>(new String[] { "Semua", "MOTOR", "MOBIL", "VAN" });
    private final JComboBox<String> metode = new JComboBox<>(new String[] { "Tunai", "Transfer", "E-Wallet" });
    private final JSpinner hari = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final JLabel total = Tema.label("Rp 0", Font.BOLD, 22, Tema.UTAMA);
    private final JButton sewa = new JButton("Sewa Sekarang");
    private List<Kendaraan> semua = new ArrayList<>(), tampil = new ArrayList<>();

    public KendaraanPanel(User user, Runnable berubah) {
        this.user = user;
        this.berubah = berubah;
        setLayout(new BorderLayout(0, 12));

        JPanel atas = Tema.kartu(new BorderLayout());
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.add(new JLabel("Cari:"));
        kiri.add(cari);
        kiri.add(jenis);
        atas.add(kiri, BorderLayout.WEST);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton tambah = new JButton("+ Tambah"), edit = new JButton("Edit"), hapus = new JButton("Hapus");
        if (user.isAdmin()) {
            kanan.add(tambah);
            kanan.add(edit);
            kanan.add(hapus);
        }
        atas.add(kanan, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel bawah = Tema.kartu(new BorderLayout());
        JPanel isian = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        isian.add(kolom("Nama penyewa", nama));
        isian.add(kolom("Lama sewa (hari)", hari));
        isian.add(kolom("Metode pembayaran", metode));
        bawah.add(isian, BorderLayout.WEST);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 4));
        aksi.add(kolom("Estimasi total", total));
        aksi.add(sewa);
        bawah.add(aksi, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        if (!user.isAdmin()) {
            nama.setText(user.getUsername());
            nama.setEditable(false);
        }
        Tema.gaya(this);
        Tema.tombol(tambah, Tema.UTAMA, Color.WHITE, Tema.UTAMA);
        Tema.tombol(hapus, Color.WHITE, Tema.MERAH, new Color(0xFCA5A5));
        Tema.tombol(sewa, Tema.UTAMA, Color.WHITE, Tema.UTAMA);
        tabel.getColumnModel().getColumn(1).setCellRenderer(Tema.pill());
        tabel.getColumnModel().getColumn(5).setCellRenderer(Tema.pill());
        tabel.getColumnModel().getColumn(0).setMaxWidth(70);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(280);

        cari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { saring(); }
            public void removeUpdate(DocumentEvent e) { saring(); }
            public void changedUpdate(DocumentEvent e) { saring(); }
        });
        jenis.addActionListener(e -> saring());
        tabel.getSelectionModel().addListSelectionListener(e -> hitung());
        hari.addChangeListener(e -> hitung());
        tambah.addActionListener(e -> form(null));
        edit.addActionListener(e -> {
            if (boleh()) form(terpilih());
        });
        hapus.addActionListener(e -> hapus());
        sewa.addActionListener(e -> sewa());
    }

    private JPanel kolom(String judul, JComponent isi) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.add(Tema.label(judul, Font.BOLD, 12, Tema.ABU), BorderLayout.NORTH);
        p.add(isi);
        return p;
    }

    public void refresh() {
        try {
            semua = dao.getAll();
            saring();
        } catch (SQLException e) {
            Util.dbError(this, e);
        }
    }

    private void saring() {
        String kata = cari.getText().trim().toLowerCase(), j = (String) jenis.getSelectedItem();
        tampil = new ArrayList<>();
        model.setRowCount(0);
        for (Kendaraan k : semua) {
            if (!j.equals("Semua") && !j.equals(k.getJenis())) continue;
            if (!k.toString().toLowerCase().contains(kata)) continue;
            tampil.add(k);
            model.addRow(new Object[] { k.getId(), k.getJenis(), k.getMerk(), k.getPlat(),
                    Util.rupiah(k.getTarifDasar()), k.getStatus().name() });
        }
        hitung();
    }

    private Kendaraan terpilih() {
        int i = tabel.getSelectedRow();
        return i >= 0 && i < tampil.size() ? tampil.get(i) : null;
    }

    private void hitung() {
        Kendaraan k = terpilih();
        total.setText(Util.rupiah(k == null ? 0 : k.hitungTarif((Integer) hari.getValue())));
        sewa.setEnabled(k != null && k.getStatus() == Kendaraan.Status.TERSEDIA);
    }

    private boolean boleh() {
        Kendaraan k = terpilih();
        if (k == null) Util.info(this, "Pilih dulu kendaraan pada tabel.");
        else if (k.getStatus() == Kendaraan.Status.DISEWA) Util.error(this, "Kendaraan sedang disewa.");
        else return true;
        return false;
    }

    private void form(Kendaraan lama) {
        JTextField plat = new JTextField(lama == null ? "" : lama.getPlat());
        JTextField merk = new JTextField(lama == null ? "" : lama.getMerk());
        JTextField tarif = new JTextField(lama == null ? "" : String.valueOf((long) lama.getTarifDasar()));
        JComboBox<String> j = new JComboBox<>(new String[] { "MOTOR", "MOBIL", "VAN" });
        JComboBox<Kendaraan.Status> st = new JComboBox<>(
                new Kendaraan.Status[] { Kendaraan.Status.TERSEDIA, Kendaraan.Status.MAINTENANCE });
        if (lama != null) {
            j.setSelectedItem(lama.getJenis());
            st.setSelectedItem(lama.getStatus());
        }
        Object[] isi = { "Plat", plat, "Nama", merk, "Jenis", j, "Tarif per hari (Rp)", tarif, "Status", st };
        if (JOptionPane.showConfirmDialog(this, isi, lama == null ? "Tambah Kendaraan" : "Edit Kendaraan",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            String p = plat.getText().trim().toUpperCase(), m = merk.getText().trim();
            double harga = Double.parseDouble(tarif.getText().trim());
            int id = lama == null ? 0 : lama.getId();
            if (p.isEmpty() || m.isEmpty() || !(harga > 0)) {
                Util.error(this, "Plat, nama, dan tarif (lebih dari 0) wajib diisi.");
                return;
            }
            if (dao.platExists(p, id)) {
                Util.error(this, "Plat " + p + " sudah terdaftar.");
                return;
            }
            Kendaraan.Status status = (Kendaraan.Status) st.getSelectedItem();
            Kendaraan k = Kendaraan.buat(id, (String) j.getSelectedItem(), p, m, harga, status);
            if (lama == null) {
                dao.tambah(k);
            } else {
                dao.ubah(k);
                dao.ubahStatus(id, status);
            }
            berubah.run();
        } catch (NumberFormatException e) {
            Util.error(this, "Tarif harus berupa angka.");
        } catch (SQLException e) {
            Util.dbError(this, e);
        }
    }

    private void hapus() {
        if (!boleh()) return;
        Kendaraan k = terpilih();
        try {
            if (dao.punyaTransaksi(k.getId())) {
                Util.error(this, "Kendaraan punya riwayat transaksi. Ubah statusnya ke MAINTENANCE lewat Edit.");
            } else if (JOptionPane.showConfirmDialog(this, "Hapus " + k + "?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dao.hapus(k.getId());
                berubah.run();
            }
        } catch (SQLException e) {
            Util.dbError(this, e);
        }
    }

    private void sewa() {
        Kendaraan k = terpilih();
        String penyewa = nama.getText().trim();
        if (k == null) return;
        if (penyewa.isEmpty() || penyewa.length() > 80) {
            Util.error(this, "Isi nama penyewa (maksimal 80 karakter).");
            return;
        }
        int h = (Integer) hari.getValue();
        if (JOptionPane.showConfirmDialog(this, "Sewa " + k + " selama " + h + " hari untuk " + penyewa + "?\n"
                + "Total: " + Util.rupiah(k.hitungTarif(h)) + "\nDenda: " + Util.rupiah(k.hitungDenda(1)) + " per jam",
                "Konfirmasi Sewa", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            Transaksi t = new TransaksiDAO().mulaiSewa(user.getId(), penyewa, k, h, (String) metode.getSelectedItem());
            if (t == null) Util.error(this, "Kendaraan tidak lagi tersedia.");
            else {
                Util.info(this, "Sewa berhasil. Kode: " + t.getKode());
                if (user.isAdmin()) nama.setText("");
                hari.setValue(1);
            }
            berubah.run();
        } catch (SQLException e) {
            Util.dbError(this, e);
        }
    }
}
