package gasrent.ui;

import gasrent.dao.TransaksiDAO;
import gasrent.model.Transaksi;
import gasrent.util.Util;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

// GUI: laporan pendapatan dari transaksi yang sudah selesai (Admin)
public class LaporanPanel extends JPanel {
    private final TransaksiDAO dao = new TransaksiDAO();
    private final DefaultTableModel model = Util.modelBaca(
            "Kode", "Customer", "Kendaraan", "Waktu Kembali", "Metode", "Biaya Sewa", "Denda", "Total");
    private final JTable tabel = Util.tabel(model);
    private final JComboBox<String> cbPeriode = new JComboBox<>(
            new String[] { "Hari ini", "7 hari terakhir", "Bulan ini", "Semua" });
    private final JLabel lblRingkasan = new JLabel(" ");

    public LaporanPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        atas.add(new JLabel("Periode:"));
        atas.add(cbPeriode);
        JButton btnTampil = new JButton("Tampilkan");
        atas.add(btnTampil);
        lblRingkasan.setFont(lblRingkasan.getFont().deriveFont(Font.BOLD, 14f));
        lblRingkasan.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(lblRingkasan, BorderLayout.SOUTH);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(220);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(150);

        cbPeriode.addActionListener(e -> refresh());
        btnTampil.addActionListener(e -> refresh());
    }

    public void refresh() {
        LocalDate hariIni = LocalDate.now();
        LocalDateTime dari = null;
        String periode = (String) cbPeriode.getSelectedItem();
        if ("Hari ini".equals(periode)) {
            dari = hariIni.atStartOfDay();
        } else if ("7 hari terakhir".equals(periode)) {
            dari = hariIni.minusDays(6).atStartOfDay();
        } else if ("Bulan ini".equals(periode)) {
            dari = hariIni.withDayOfMonth(1).atStartOfDay();
        }
        List<Transaksi> hasil;
        try {
            hasil = dao.getSelesai(dari);
        } catch (SQLException e) {
            Util.dbError(this, e);
            return;
        }
        model.setRowCount(0);
        double sewa = 0;
        double denda = 0;
        double total = 0;
        for (Transaksi t : hasil) {
            sewa += t.getBiayaSewa();
            denda += t.getDenda();
            total += t.getTotalBiaya();
            model.addRow(new Object[] { t.getKode(), t.getNamaCustomer(), t.getKendaraan().toString(),
                    Util.waktu(t.getWaktuKembali()), t.getMetode(), Util.rupiah(t.getBiayaSewa()),
                    Util.rupiah(t.getDenda()), Util.rupiah(t.getTotalBiaya()) });
        }
        lblRingkasan.setText("Transaksi: " + hasil.size() + "   |   Pendapatan sewa: " + Util.rupiah(sewa)
                + "   |   Total denda: " + Util.rupiah(denda) + "   |   Total pendapatan: " + Util.rupiah(total));
    }
}
