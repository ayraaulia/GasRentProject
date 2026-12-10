package gasrent.ui;

import gasrent.dao.KendaraanDAO;
import gasrent.dao.TransaksiDAO;
import gasrent.model.Kendaraan;
import gasrent.model.Transaksi;
import gasrent.model.User;
import gasrent.util.Format;
import gasrent.util.SimClock;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/** Form booking: pilih kendaraan tersedia, tentukan durasi, lihat estimasi biaya, lalu konfirmasi. */
public class BookingPanel extends JPanel implements Refreshable {
    private final User user;
    private final Runnable setelahSewa;
    private final KendaraanDAO kendaraanDao = new KendaraanDAO();
    private final TransaksiDAO transaksiDao = new TransaksiDAO();

    private final DefaultTableModel model = UiUtil.modelBaca(
            "Plat", "Merk", "Jenis", "Tarif / Hari", "Keterangan Tarif");
    private final JTable tabel = UiUtil.tabel(model);
    private final JSpinner spHari = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final JCheckBox chkSupir = new JCheckBox("Dengan supir");
    private final JLabel lblPilihan = new JLabel(" ");
    private final JLabel lblEstimasi = new JLabel(" ");
    private final JLabel lblDenda = new JLabel(" ");
    private final JButton btnSewa = new JButton("Konfirmasi Sewa");
    private final JLabel lblGambar = new JLabel();
    private List<Kendaraan> tersedia = new ArrayList<>();

    public BookingPanel(User user, Runnable setelahSewa) {
        this.user = user;
        this.setelahSewa = setelahSewa;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(new JLabel("Pilih kendaraan yang tersedia:"), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(330);
        UiUtil.pasangIkonJenis(tabel, 2);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        baris1.add(new JLabel("Durasi sewa (hari):"));
        baris1.add(spHari);
        baris1.add(chkSupir);
        lblEstimasi.setFont(lblEstimasi.getFont().deriveFont(Font.BOLD, 18f));
        lblEstimasi.setForeground(UiUtil.BRAND);
        JPanel baris2 = rata(lblPilihan);
        JPanel baris3 = rata(lblEstimasi);
        JPanel baris4 = rata(lblDenda);
        JPanel baris5 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        baris5.add(btnSewa);

        form.add(baris1);
        form.add(baris2);
        form.add(baris3);
        form.add(baris4);
        form.add(baris5);
        lblGambar.setPreferredSize(new Dimension(260, 140));
        lblGambar.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel selatan = new JPanel(new BorderLayout(12, 0));
        selatan.add(form, BorderLayout.CENTER);
        selatan.add(lblGambar, BorderLayout.EAST);
        add(selatan, BorderLayout.SOUTH);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                perbaruiEstimasi();
            }
        });
        spHari.addChangeListener(e -> perbaruiEstimasi());
        chkSupir.addActionListener(e -> perbaruiEstimasi());
        btnSewa.addActionListener(e -> konfirmasi());
        perbaruiEstimasi();
    }

    private JPanel rata(JLabel label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        p.add(label);
        return p;
    }

    @Override
    public void refresh() {
        try {
            tersedia = kendaraanDao.getByStatus(Kendaraan.Status.TERSEDIA);
            model.setRowCount(0);
            for (Kendaraan k : tersedia) {
                model.addRow(new Object[] { k.getPlat(), k.getMerk(), k.getJenis(),
                        Format.rupiah(k.getTarifDasar()), k.getCatatanTarif() });
            }
            perbaruiEstimasi();
        } catch (SQLException e) {
            UiUtil.dbError(this, e);
        }
    }

    private Kendaraan terpilih() {
        int baris = tabel.getSelectedRow();
        return baris >= 0 && baris < tersedia.size() ? tersedia.get(baris) : null;
    }

    private boolean pakaiSupir(Kendaraan k) {
        return k.supirWajib() || (k.supirOpsional() && chkSupir.isSelected());
    }

    private void perbaruiEstimasi() {
        Kendaraan k = terpilih();
        if (k == null) {
            lblPilihan.setText("Belum ada kendaraan yang dipilih.");
            lblEstimasi.setText(" ");
            lblDenda.setText(" ");
            lblGambar.setIcon(null);
            chkSupir.setEnabled(false);
            chkSupir.setSelected(false);
            btnSewa.setEnabled(false);
            return;
        }
        chkSupir.setEnabled(k.supirOpsional());
        if (k.supirWajib()) {
            chkSupir.setSelected(true);
        } else if (!k.supirOpsional()) {
            chkSupir.setSelected(false);
        }
        int hari = (Integer) spHari.getValue();
        // tarif dihitung oleh subclass yang sesuai (Motor, Mobil, atau Van)
        double estimasi = k.hitungTarif(hari, pakaiSupir(k));
        lblPilihan.setText("Dipilih: " + k + " (" + k.getJenis() + ") - " + k.getCatatanTarif());
        lblEstimasi.setText("Estimasi biaya: " + Format.rupiah(estimasi));
        lblDenda.setText("Denda keterlambatan: " + Format.rupiah(k.hitungDenda(1)) + " per jam");
        lblGambar.setIcon(Gambar.ikonJenis(k.getJenis(), 250, 135));
        btnSewa.setEnabled(true);
    }

    private void konfirmasi() {
        Kendaraan k = terpilih();
        if (k == null) {
            return;
        }
        int hari = (Integer) spHari.getValue();
        boolean supir = pakaiSupir(k);
        String pesan = "Sewa " + k + " selama " + hari + " hari" + (supir ? " (dengan supir)" : "") + "?\n"
                + "Estimasi biaya: " + Format.rupiah(k.hitungTarif(hari, supir)) + "\n"
                + "Denda keterlambatan: " + Format.rupiah(k.hitungDenda(1)) + " per jam";
        int pilihan = JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi Sewa", JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Transaksi t = transaksiDao.mulaiSewa(user.getId(), user.getUsername(), k, supir, hari);
            if (t == null) {
                UiUtil.error(this, "Kendaraan tidak lagi tersedia. Silakan pilih kendaraan lain.");
                refresh();
                return;
            }
            UiUtil.info(this, "Booking berhasil! Kode transaksi: " + t.getKode() + "\n"
                    + "Batas pengembalian: " + Format.waktu(t.getBatasKembaliNyata())
                    + (SimClock.isDemo() ? "\n(Mode demo: 1 detik = 1 jam)" : ""));
            spHari.setValue(1);
            refresh();
            setelahSewa.run();
        } catch (SQLException e) {
            UiUtil.dbError(this, e);
        }
    }
}
