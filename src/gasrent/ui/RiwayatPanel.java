package gasrent.ui;

import gasrent.dao.TransaksiDAO;
import gasrent.model.Printable;
import gasrent.model.Transaksi;
import gasrent.model.User;
import gasrent.util.Format;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Riwayat seluruh transaksi milik Customer yang sedang login. */
public class RiwayatPanel extends JPanel implements Refreshable {
    private final User user;
    private final TransaksiDAO dao = new TransaksiDAO();
    private final DefaultTableModel model = UiUtil.modelBaca(
            "Kode", "Kendaraan", "Mulai", "Kembali", "Durasi", "Supir", "Denda", "Total", "Status");
    private final JTable tabel = UiUtil.tabel(model);
    private final JComboBox<String> cbStatus = new JComboBox<>(
            new String[] { "Semua", "AKTIF", "TERLAMBAT", "SELESAI" });
    private List<Transaksi> semua = new ArrayList<>();
    private List<Transaksi> tampil = new ArrayList<>();

    public RiwayatPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        atas.add(new JLabel("Status:"));
        atas.add(cbStatus);
        JButton btnMuat = new JButton("Muat Ulang");
        JButton btnStruk = new JButton("Cetak Struk");
        atas.add(btnMuat);
        atas.add(btnStruk);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        UiUtil.warnaiStatus(tabel, 8);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(240);

        cbStatus.addActionListener(e -> terapkanFilter());
        btnMuat.addActionListener(e -> refresh());
        btnStruk.addActionListener(e -> cetakStruk());
    }

    @Override
    public void refresh() {
        try {
            semua = dao.getRiwayatByUser(user.getId());
            terapkanFilter();
        } catch (SQLException e) {
            UiUtil.dbError(this, e);
        }
    }

    private void terapkanFilter() {
        String status = (String) cbStatus.getSelectedItem();
        model.setRowCount(0);
        tampil = new ArrayList<>();
        for (Transaksi t : semua) {
            if (!"Semua".equals(status) && !t.getStatus().name().equals(status)) {
                continue;
            }
            tampil.add(t);
            boolean selesai = t.getStatus() == Transaksi.Status.SELESAI;
            model.addRow(new Object[] {
                    t.getKode(),
                    t.getKendaraan().toString(),
                    Format.waktu(t.getWaktuMulai()),
                    Format.waktu(t.getWaktuKembali()),
                    t.getDurasiHari() + " hari",
                    t.isDenganSupir() ? "Ya" : "Tidak",
                    selesai ? Format.rupiah(t.getDenda()) : "-",
                    selesai ? Format.rupiah(t.getTotalBiaya()) : "-",
                    t.getStatus().name() });
        }
    }

    private void cetakStruk() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= tampil.size()) {
            UiUtil.info(this, "Pilih dulu transaksi yang ingin dicetak.");
            return;
        }
        Transaksi t = tampil.get(baris);
        if (t.getStatus() != Transaksi.Status.SELESAI) {
            UiUtil.error(this, "Struk hanya bisa dicetak untuk transaksi yang sudah selesai.");
            return;
        }
        try {
            Printable p = t; // dipakai lewat interface Printable
            UiUtil.info(this, "Struk tersimpan di:\n" + p.cetakStruk());
        } catch (IOException e) {
            UiUtil.error(this, "Gagal mencetak struk: " + e.getMessage());
        }
    }
}
