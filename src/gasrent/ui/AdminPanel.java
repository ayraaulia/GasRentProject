package gasrent.ui;

import gasrent.dao.KendaraanDAO;
import gasrent.model.Kendaraan;
import gasrent.model.KendaraanFactory;
import gasrent.util.Format;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Kelola kendaraan (tambah, ubah, hapus, set status). Khusus Admin. */
public class AdminPanel extends JPanel implements Refreshable {
    private final KendaraanDAO dao = new KendaraanDAO();
    private final DefaultTableModel model = UiUtil.modelBaca(
            "Plat", "Merk", "Jenis", "Tarif / Hari", "Status");
    private final JTable tabel = UiUtil.tabel(model);
    private final JTextField tfPlat = new JTextField(10);
    private final JTextField tfMerk = new JTextField(12);
    private final JTextField tfTarif = new JTextField(10);
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[] { "MOTOR", "MOBIL", "VAN" });
    private List<Kendaraan> daftar = new ArrayList<>();

    public AdminPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(new JScrollPane(tabel), BorderLayout.CENTER);
        UiUtil.warnaiStatus(tabel, 4);
        UiUtil.pasangIkonJenis(tabel, 2);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        JPanel isian = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        isian.add(new JLabel("Plat:"));
        isian.add(tfPlat);
        isian.add(new JLabel("Merk:"));
        isian.add(tfMerk);
        isian.add(new JLabel("Jenis:"));
        isian.add(cbJenis);
        isian.add(new JLabel("Tarif / hari (Rp):"));
        isian.add(tfTarif);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah Data");
        JButton btnHapus = new JButton("Hapus");
        JButton btnMaintenance = new JButton("Set Maintenance");
        JButton btnTersedia = new JButton("Set Tersedia");
        JButton btnBersih = new JButton("Bersihkan Form");
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnMaintenance);
        tombol.add(btnTersedia);
        tombol.add(btnBersih);

        form.add(isian);
        form.add(tombol);
        add(form, BorderLayout.SOUTH);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiForm();
            }
        });
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnMaintenance.addActionListener(e -> ubahStatus(Kendaraan.Status.MAINTENANCE));
        btnTersedia.addActionListener(e -> ubahStatus(Kendaraan.Status.TERSEDIA));
        btnBersih.addActionListener(e -> bersihkan());
    }

    @Override
    public void refresh() {
        try {
            daftar = dao.getAll();
        } catch (SQLException e) {
            UiUtil.dbError(this, e);
            return;
        }
        model.setRowCount(0);
        for (Kendaraan k : daftar) {
            model.addRow(new Object[] { k.getPlat(), k.getMerk(), k.getJenis(),
                    Format.rupiah(k.getTarifDasar()), k.getStatus().name() });
        }
    }

    private Kendaraan terpilih() {
        int baris = tabel.getSelectedRow();
        return baris >= 0 && baris < daftar.size() ? daftar.get(baris) : null;
    }

    private void isiForm() {
        Kendaraan k = terpilih();
        if (k == null) {
            return;
        }
        tfPlat.setText(k.getPlat());
        tfMerk.setText(k.getMerk());
        tfTarif.setText(String.valueOf((long) k.getTarifDasar()));
        cbJenis.setSelectedItem(k.getJenis());
    }

    private void bersihkan() {
        tabel.clearSelection();
        tfPlat.setText("");
        tfMerk.setText("");
        tfTarif.setText("");
        cbJenis.setSelectedIndex(0);
    }

    /** Membaca dan memvalidasi isian form. Mengembalikan null (dan menampilkan pesan) bila tidak valid. */
    private Kendaraan bacaForm(int id, Kendaraan.Status status) {
        String plat = tfPlat.getText().trim().toUpperCase();
        String merk = tfMerk.getText().trim();
        String teksTarif = tfTarif.getText().trim();
        if (plat.isEmpty() || merk.isEmpty() || teksTarif.isEmpty()) {
            UiUtil.error(this, "Plat, merk, dan tarif wajib diisi.");
            return null;
        }
        double tarif;
        try {
            tarif = Double.parseDouble(teksTarif);
        } catch (NumberFormatException e) {
            UiUtil.error(this, "Tarif harus berupa angka.");
            return null;
        }
        if (tarif <= 0) {
            UiUtil.error(this, "Tarif harus lebih dari 0.");
            return null;
        }
        return KendaraanFactory.buat(id, (String) cbJenis.getSelectedItem(), plat, merk, tarif, status);
    }

    private void tambah() {
        Kendaraan k = bacaForm(0, Kendaraan.Status.TERSEDIA);
        if (k == null) {
            return;
        }
        try {
            if (dao.platExists(k.getPlat(), 0)) {
                UiUtil.error(this, "Plat " + k.getPlat() + " sudah terdaftar.");
                return;
            }
            dao.insert(k);
            UiUtil.info(this, "Kendaraan berhasil ditambahkan.");
            bersihkan();
            refresh();
        } catch (SQLException e) {
            UiUtil.dbError(this, e);
        }
    }

    private void ubah() {
        Kendaraan lama = terpilih();
        if (lama == null) {
            UiUtil.info(this, "Pilih dulu kendaraan yang ingin diubah.");
            return;
        }
        if (lama.getStatus() == Kendaraan.Status.DISEWA) {
            UiUtil.error(this, "Kendaraan sedang disewa dan tidak dapat diubah.");
            return;
        }
        Kendaraan baru = bacaForm(lama.getId(), lama.getStatus());
        if (baru == null) {
            return;
        }
        try {
            if (dao.platExists(baru.getPlat(), lama.getId())) {
                UiUtil.error(this, "Plat " + baru.getPlat() + " sudah dipakai kendaraan lain.");
                return;
            }
            dao.update(baru);
            UiUtil.info(this, "Data kendaraan berhasil diubah.");
            refresh();
        } catch (SQLException e) {
            UiUtil.dbError(this, e);
        }
    }

    private void hapus() {
        Kendaraan k = terpilih();
        if (k == null) {
            UiUtil.info(this, "Pilih dulu kendaraan yang ingin dihapus.");
            return;
        }
        if (k.getStatus() == Kendaraan.Status.DISEWA) {
            UiUtil.error(this, "Kendaraan sedang disewa dan tidak dapat dihapus.");
            return;
        }
        try {
            if (dao.punyaTransaksi(k.getId())) {
                UiUtil.error(this, "Kendaraan ini sudah memiliki riwayat transaksi sehingga tidak dapat dihapus.\n"
                        + "Gunakan 'Set Maintenance' bila kendaraan tidak ingin disewakan.");
                return;
            }
            int pilihan = JOptionPane.showConfirmDialog(this, "Hapus kendaraan " + k + "?",
                    "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (pilihan == JOptionPane.YES_OPTION) {
                dao.hapus(k.getId());
                bersihkan();
                refresh();
            }
        } catch (SQLException e) {
            UiUtil.dbError(this, e);
        }
    }

    private void ubahStatus(Kendaraan.Status target) {
        Kendaraan k = terpilih();
        if (k == null) {
            UiUtil.info(this, "Pilih dulu kendaraan.");
            return;
        }
        if (k.getStatus() == Kendaraan.Status.DISEWA) {
            UiUtil.error(this, "Status kendaraan yang sedang disewa tidak dapat diubah.");
            return;
        }
        try {
            dao.updateStatus(k.getId(), target);
            refresh();
        } catch (SQLException e) {
            UiUtil.dbError(this, e);
        }
    }
}
