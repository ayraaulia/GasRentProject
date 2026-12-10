package gasrent.ui;

import gasrent.dao.KendaraanDAO;
import gasrent.model.Kendaraan;
import gasrent.util.Format;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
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

/** Daftar seluruh kendaraan beserta statusnya. Dipakai Customer dan Admin. */
public class KatalogPanel extends JPanel implements Refreshable {
    private final KendaraanDAO dao = new KendaraanDAO();
    private final DefaultTableModel model = UiUtil.modelBaca(
            "Plat", "Merk", "Jenis", "Tarif / Hari", "Status", "Keterangan Tarif");
    private final JTable tabel = UiUtil.tabel(model);
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[] { "Semua", "MOTOR", "MOBIL", "VAN" });
    private final JComboBox<String> cbStatus = new JComboBox<>(
            new String[] { "Semua", "TERSEDIA", "DISEWA", "MAINTENANCE" });
    private List<Kendaraan> semua = new ArrayList<>();

    public KatalogPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        atas.add(new JLabel("Jenis:"));
        atas.add(cbJenis);
        atas.add(new JLabel("Status:"));
        atas.add(cbStatus);
        JButton btnMuat = new JButton("Muat Ulang");
        atas.add(btnMuat);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        UiUtil.warnaiStatus(tabel, 4);
        UiUtil.pasangIkonJenis(tabel, 2);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(330);

        cbJenis.addActionListener(e -> terapkanFilter());
        cbStatus.addActionListener(e -> terapkanFilter());
        btnMuat.addActionListener(e -> refresh());
    }

    @Override
    public void refresh() {
        try {
            semua = dao.getAll();
            terapkanFilter();
        } catch (SQLException e) {
            UiUtil.dbError(this, e);
        }
    }

    private void terapkanFilter() {
        String jenis = (String) cbJenis.getSelectedItem();
        String status = (String) cbStatus.getSelectedItem();
        model.setRowCount(0);
        for (Kendaraan k : semua) {
            if (!"Semua".equals(jenis) && !k.getJenis().equals(jenis)) {
                continue;
            }
            if (!"Semua".equals(status) && !k.getStatus().name().equals(status)) {
                continue;
            }
            // getJenis() dan getCatatanTarif() dijawab oleh subclass masing-masing (polymorphism)
            model.addRow(new Object[] { k.getPlat(), k.getMerk(), k.getJenis(),
                    Format.rupiah(k.getTarifDasar()), k.getStatus().name(), k.getCatatanTarif() });
        }
    }
}
