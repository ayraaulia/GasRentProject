package gasrent.ui;

import gasrent.model.User;
import gasrent.util.SimClock;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/** Jendela utama. Tab yang tampil ditentukan oleh user.getDashboard() sehingga berbeda untuk tiap peran. */
public class MainFrame extends JFrame {
    private final User user;
    private final JTabbedPane tab = new JTabbedPane();
    private RentalAktifPanel rentalPanel;

    public MainFrame(User user) {
        this.user = user;
        setTitle("GasRent - " + user.getUsername());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 650);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        Image ikonJendela = Gambar.muat("icon.png");
        if (ikonJendela != null) {
            setIconImage(ikonJendela);
        }
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);
        add(tab, BorderLayout.CENTER);

        for (String nama : user.getDashboard()) {
            tab.addTab(nama, buatPanel(nama));
        }
        tab.addChangeListener(e -> {
            Component c = tab.getSelectedComponent();
            if (c instanceof Refreshable) {
                ((Refreshable) c).refresh();
            }
        });
        for (int i = 0; i < tab.getTabCount(); i++) {
            Component c = tab.getComponentAt(i);
            if (c instanceof Refreshable) {
                ((Refreshable) c).refresh();
            }
        }
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                hentikanMonitor();
            }
        });
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiUtil.BRAND);
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel judul = new JLabel("GasRent");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        judul.setForeground(Color.WHITE);
        JLabel sapaan = new JLabel("   Halo, " + user.getUsername() + " (" + user.getRole() + ")");
        sapaan.setForeground(Color.WHITE);
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        kiri.setOpaque(false);
        ImageIcon ikonHeader = Gambar.ikon("icon_header.png", 34, 34);
        if (ikonHeader != null) {
            JLabel lblIkon = new JLabel(ikonHeader);
            lblIkon.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
            kiri.add(lblIkon);
        }
        kiri.add(judul);
        kiri.add(sapaan);
        header.add(kiri, BorderLayout.WEST);

        JCheckBox chkDemo = new JCheckBox("Mode demo (1 detik = 1 jam)", SimClock.isDemo());
        chkDemo.setOpaque(false);
        chkDemo.setForeground(Color.WHITE);
        chkDemo.addActionListener(e -> {
            SimClock.setDemo(chkDemo.isSelected());
            if (rentalPanel != null) {
                rentalPanel.refresh();
            }
        });
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> logout());
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        kanan.setOpaque(false);
        kanan.add(chkDemo);
        kanan.add(btnLogout);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    private Component buatPanel(String nama) {
        switch (nama) {
            case "Katalog":
                return new KatalogPanel();
            case "Booking":
                return new BookingPanel(user, () -> pilihTab("Rental Aktif"));
            case "Rental Aktif":
                rentalPanel = new RentalAktifPanel(user);
                return rentalPanel;
            case "Riwayat":
                return new RiwayatPanel(user);
            case "Kelola Kendaraan":
                return new AdminPanel();
            case "Laporan":
                return new LaporanPanel();
            default:
                return new JPanel();
        }
    }

    private void pilihTab(String nama) {
        int indeks = tab.indexOfTab(nama);
        if (indeks >= 0) {
            tab.setSelectedIndex(indeks);
        }
    }

    private void hentikanMonitor() {
        if (rentalPanel != null) {
            rentalPanel.berhenti();
        }
    }

    private void logout() {
        hentikanMonitor();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
