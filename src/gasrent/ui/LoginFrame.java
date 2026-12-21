package gasrent.ui;

import gasrent.dao.DatabaseConnection;
import gasrent.model.User;
import gasrent.util.Util;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// GUI: jendela login + register Customer (titik masuk aplikasi: jalankan main di class ini)
public class LoginFrame extends JFrame {
    // ---------- palet warna ----------
    private static final Color ORANYE = new Color(0x4F46E5);
    private static final Color ORANYE_GELAP = new Color(0x4338CA);
    private static final Color ORANYE_PEKAT = new Color(0x3730A3);
    private static final Color ORANYE_TERANG = new Color(0x6366F1);
    private static final Color TEKS = new Color(0x111827);
    private static final Color ABU = new Color(0x6B7280);
    private static final Color ABU_MUDA = new Color(0x9CA3AF);
    private static final Color GARIS = new Color(0xE5E7EB);

    private static final String FAMILI = pilihFamili("Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Arial");

    private final JTextField tfUsername = new KolomTeks("Masukkan username");
    private final JPasswordField pfPassword = new JPasswordField();

    public LoginFrame() {
        setTitle("Masuk - Rental Kendaraan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Image ikonJendela = Util.muatGambar("icon.png");
        setIconImage(ikonJendela != null ? ikonJendela : buatIkonJendela());
        setResizable(false);

        JPanel isi = new JPanel(new BorderLayout());
        isi.add(new PanelMerek(), BorderLayout.WEST);
        isi.add(buatPanelForm(), BorderLayout.CENTER);
        setContentPane(isi);
        pack();
        setLocationRelativeTo(null);

        // fokus awal di kolom username (sesudah jendela tampil)
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                tfUsername.requestFocusInWindow();
            }
        });
    }

    // ================= PANEL KANAN: FORM LOGIN =================

    private JPanel buatPanelForm() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(58, 56, 26, 56));
        p.setPreferredSize(new Dimension(462, 500));

        JLabel judul = label("Selamat datang", Font.BOLD, 28, TEKS);
        JLabel sub = label("Masuk dengan akunmu untuk melanjutkan.", Font.PLAIN, 13, ABU);

        JLabel lblUser = label("Username", Font.BOLD, 13, TEKS);
        JLabel lblPass = label("Password", Font.BOLD, 13, TEKS);

        JButton btnMasuk = new TombolUtama("Masuk");
        btnMasuk.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnMasuk);

        JPanel barisDaftar = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        barisDaftar.setOpaque(false);
        barisDaftar.setAlignmentX(LEFT_ALIGNMENT);
        barisDaftar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        JLabel tanya = label("Belum punya akun?", Font.PLAIN, 13, ABU);
        JLabel daftar = label("Daftar", Font.BOLD, 13, ORANYE);
        daftar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        daftar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                register();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                daftar.setForeground(ORANYE_PEKAT);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                daftar.setForeground(ORANYE);
            }
        });
        barisDaftar.add(tanya);
        barisDaftar.add(daftar);

        JPanel barisBawaan = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        barisBawaan.setOpaque(false);
        barisBawaan.setAlignmentX(LEFT_ALIGNMENT);
        barisBawaan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        barisBawaan.add(label("Akun bawaan: admin / admin123", Font.PLAIN, 12, ABU));

        p.add(judul);
        p.add(Box.createVerticalStrut(10));
        p.add(sub);
        p.add(Box.createVerticalStrut(30));
        p.add(lblUser);
        p.add(Box.createVerticalStrut(8));
        p.add(new KotakIsian(tfUsername));
        p.add(Box.createVerticalStrut(16));
        p.add(lblPass);
        p.add(Box.createVerticalStrut(8));
        p.add(new KotakIsian(pfPassword));
        p.add(Box.createVerticalStrut(26));
        p.add(btnMasuk);
        p.add(Box.createVerticalStrut(20));
        p.add(barisDaftar);
        p.add(Box.createVerticalGlue());
        p.add(barisBawaan);
        return p;
    }

    private static JLabel label(String teks, int gaya, int ukuran, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(font(gaya, ukuran));
        l.setForeground(warna);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    // ================= FONT =================

    private static String pilihFamili(String... kandidat) {
        Set<String> ada = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String nama : kandidat) {
            if (ada.contains(nama)) {
                return nama;
            }
        }
        return Font.SANS_SERIF;
    }

    private static Font font(int gaya, int ukuran) {
        return new Font(FAMILI, gaya, ukuran);
    }

    private static void aktifkanAntiAlias(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    // ================= IKON JENDELA =================

    /** Ikon cadangan bila assets/icon.png tidak ada: kotak oranye polos. */
    private static Image buatIkonJendela() {
        int px = 64;
        BufferedImage img = new BufferedImage(px, px, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        aktifkanAntiAlias(g);
        g.setPaint(new GradientPaint(0, 0, ORANYE_GELAP, px, px, ORANYE_TERANG));
        g.fill(new RoundRectangle2D.Double(0, 0, px, px, 16, 16));
        g.dispose();
        return img;
    }

    // ================= PANEL KIRI: MEREK =================

    private static class PanelMerek extends JPanel {
        private static final String[] FITUR = {
            "Mobil & motor dalam satu daftar",
            "Denda keterlambatan otomatis",
            "Cetak struk & laporan bulanan"
        };

        PanelMerek() {
            setPreferredSize(new Dimension(398, 500));
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            aktifkanAntiAlias(g2);
            int w = getWidth();
            int h = getHeight();

            // latar gradasi
            g2.setPaint(new GradientPaint(0, 0, ORANYE_GELAP, w, h, ORANYE_TERANG));
            g2.fillRect(0, 0, w, h);

            // lingkaran dekoratif
            g2.setColor(new Color(255, 255, 255, 22));
            g2.fill(new Ellipse2D.Double(w - 170, -90, 250, 250));
            g2.setColor(new Color(255, 255, 255, 16));
            g2.fill(new Ellipse2D.Double(-110, h - 150, 270, 270));
            g2.setColor(new Color(255, 255, 255, 24));
            g2.fill(new Ellipse2D.Double(w - 90, h - 90, 150, 150));

            // logo GasRent (assets/icon_header.png) + nama aplikasi
            int x = 44;
            Image logo = Util.muatGambar("icon_header.png");
            if (logo != null) {
                g2.drawImage(logo, x, 51, 58, 58, null);
            } else {
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(x, 51, 58, 58, 16, 16));
            }
            g2.setColor(Color.WHITE);
            g2.setFont(font(Font.BOLD, 30));
            tulis(g2, "GasRent", x, 163);

            // deskripsi
            g2.setColor(new Color(255, 255, 255, 220));
            g2.setFont(font(Font.PLAIN, 14));
            tulisBungkus(g2,
                    "Kelola armada, penyewaan, pengembalian, dan laporan pendapatan dalam satu aplikasi yang rapi.",
                    x, 204, w - x - 22, 22);

            // daftar fitur
            int y = 277;
            for (String fitur : FITUR) {
                g2.setColor(new Color(255, 255, 255, 46));
                g2.fill(new Ellipse2D.Double(x, y - 9, 18, 18));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D centang = new Path2D.Double();
                centang.moveTo(x + 5, y + 0.5);
                centang.lineTo(x + 8, y + 3.5);
                centang.lineTo(x + 13, y - 3);
                g2.draw(centang);
                g2.setFont(font(Font.PLAIN, 14));
                tulis(g2, fitur, x + 28, y);
                y += 31;
            }
            g2.dispose();
        }

        /** Menulis teks dengan titik tengah vertikal di yTengah. */
        private static void tulis(Graphics2D g2, String teks, int x, int yTengah) {
            FontMetrics fm = g2.getFontMetrics();
            int baseline = yTengah + (fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(teks, x, baseline);
        }

        /** Menulis paragraf yang dipotong per kata sesuai lebar maksimum. */
        private static void tulisBungkus(Graphics2D g2, String teks, int x, int yTengah, int lebarMaks, int tinggiBaris) {
            FontMetrics fm = g2.getFontMetrics();
            StringBuilder baris = new StringBuilder();
            int y = yTengah;
            for (String kata : teks.split(" ")) {
                String coba = baris.length() == 0 ? kata : baris + " " + kata;
                if (fm.stringWidth(coba) > lebarMaks && baris.length() > 0) {
                    tulis(g2, baris.toString(), x, y);
                    y += tinggiBaris;
                    baris = new StringBuilder(kata);
                } else {
                    baris = new StringBuilder(coba);
                }
            }
            if (baris.length() > 0) {
                tulis(g2, baris.toString(), x, y);
            }
        }
    }

    // ================= KOMPONEN FORM =================

    /** Kolom teks dengan teks petunjuk abu-abu saat kosong. */
    private static class KolomTeks extends JTextField {
        private final String petunjuk;

        KolomTeks(String petunjuk) {
            this.petunjuk = petunjuk;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (petunjuk != null && getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                aktifkanAntiAlias(g2);
                g2.setColor(ABU_MUDA);
                g2.setFont(getFont());
                Insets in = getInsets();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(petunjuk, in.left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        }
    }

    /** Pembungkus kolom isian: sudut membulat, garis tipis abu-abu, garis tebal indigo saat difokus. */
    private static class KotakIsian extends JPanel {
        private final JTextField isi;

        KotakIsian(JTextField isi) {
            super(new BorderLayout());
            this.isi = isi;
            setOpaque(false);
            setAlignmentX(LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(100, 36));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

            isi.setOpaque(false);
            isi.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            isi.setFont(font(Font.PLAIN, 14));
            isi.setForeground(TEKS);
            isi.setCaretColor(TEKS);
            isi.setSelectionColor(new Color(0xFFE0B2));
            isi.setSelectedTextColor(TEKS);
            isi.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
            add(isi, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aktifkanAntiAlias(g2);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 10, 10));
            boolean fokus = isi.hasFocus();
            g2.setStroke(new BasicStroke(fokus ? 2f : 1f));
            g2.setColor(fokus ? ORANYE : GARIS);
            g2.draw(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 10, 10));
            g2.dispose();
        }
    }

    /** Tombol utama berwarna indigo dengan sudut membulat. */
    private static class TombolUtama extends JButton {
        TombolUtama(String teks) {
            super(teks);
            setFont(font(Font.BOLD, 14));
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(100, 43));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aktifkanAntiAlias(g2);
            int w = getWidth();
            int h = getHeight();
            ButtonModel m = getModel();
            g2.setColor(m.isPressed() ? ORANYE_PEKAT : m.isRollover() ? ORANYE_GELAP : ORANYE);
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 10, 10));
            if (isFocusOwner()) {
                g2.setColor(new Color(0xFFAB91));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 8, 8));
            }
            g2.setColor(getForeground());
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (w - fm.stringWidth(getText())) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    // ---------- JDBC langsung di sini (seperti RentalKendaraan) agar tidak perlu class UserDAO ----------

    /** Mengembalikan User bila username dan password cocok, atau null bila salah. */
    public static User cekLogin(String username, String password) throws SQLException {
        String sql = "SELECT id, username, role FROM users WHERE username = ? AND password = ?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, Util.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new User(rs.getInt("id"), rs.getString("username"), User.Role.valueOf(rs.getString("role")));
            }
        }
    }

    /** Mendaftarkan Customer baru. Mengembalikan false bila username sudah dipakai. */
    public static boolean daftar(String username, String password) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            try (PreparedStatement cek = c.prepareStatement("SELECT 1 FROM users WHERE username = ?")) {
                cek.setString(1, username);
                try (ResultSet rs = cek.executeQuery()) {
                    if (rs.next()) {
                        return false;
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO users (username, password, role) VALUES (?, ?, 'CUSTOMER')")) {
                ps.setString(1, username);
                ps.setString(2, Util.hash(password));
                return ps.executeUpdate() == 1;
            }
        }
    }

    private void login() {
        String username = tfUsername.getText().trim();
        String password = new String(pfPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            Util.error(this, "Username dan password wajib diisi.");
            return;
        }
        try {
            User user = cekLogin(username, password);
            if (user == null) {
                Util.error(this, "Username atau password salah.");
                return;
            }
            new MainFrame(user).setVisible(true);
            dispose();
        } catch (SQLException e) {
            Util.dbError(this, e);
        }
    }

    private void register() {
        JTextField tfUser = new JTextField(15);
        JPasswordField pf1 = new JPasswordField(15);
        JPasswordField pf2 = new JPasswordField(15);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Username"));
        form.add(tfUser);
        form.add(new JLabel("Password"));
        form.add(pf1);
        form.add(new JLabel("Ulangi password"));
        form.add(pf2);
        int pilihan = JOptionPane.showConfirmDialog(this, form, "Daftar Customer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }
        String username = tfUser.getText().trim();
        String p1 = new String(pf1.getPassword());
        String p2 = new String(pf2.getPassword());
        if (username.length() < 3) {
            Util.error(this, "Username minimal 3 karakter.");
        } else if (p1.length() < 4) {
            Util.error(this, "Password minimal 4 karakter.");
        } else if (!p1.equals(p2)) {
            Util.error(this, "Password dan ulangi password tidak cocok.");
        } else {
            try {
                if (daftar(username, p1)) {
                    Util.info(this, "Registrasi berhasil! Silakan login.");
                    tfUsername.setText(username);
                    pfPassword.setText("");
                    pfPassword.requestFocusInWindow();
                } else {
                    Util.error(this, "Username sudah digunakan.");
                }
            } catch (SQLException e) {
                Util.dbError(this, e);
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // tetap memakai tampilan bawaan Swing
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}