package gasrent.ui;

import gasrent.dao.UserDAO;
import gasrent.model.User;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Jendela login dan registrasi Customer. */
public class LoginFrame extends JFrame {
    private final UserDAO userDao = new UserDAO();
    private final JTextField tfUsername = new JTextField(16);
    private final JPasswordField pfPassword = new JPasswordField(16);

    public LoginFrame() {
        setTitle("GasRent - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(430, 400);
        setResizable(false);
        setLocationRelativeTo(null);
        Image ikonJendela = Gambar.muat("icon.png");
        if (ikonJendela != null) {
            setIconImage(ikonJendela);
        }

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridwidth = 2;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 4, 0);

        JLabel judul = new JLabel("GasRent", SwingConstants.CENTER);
        ImageIcon logo = Gambar.ikon("logo.png", 320, 92);
        g.gridy = 0;
        if (logo != null) {
            judul.setText(null);
            judul.setIcon(logo);
            g.insets = new Insets(0, 0, 22, 0);
            isi.add(judul, g);
        } else {
            judul.setFont(judul.getFont().deriveFont(Font.BOLD, 38f));
            judul.setForeground(UiUtil.BRAND);
            isi.add(judul, g);
            JLabel tagline = new JLabel("Sewa cepat, balik tepat waktu.", SwingConstants.CENTER);
            tagline.setForeground(Color.GRAY);
            g.gridy = 1;
            g.insets = new Insets(0, 0, 22, 0);
            isi.add(tagline, g);
        }

        g.gridwidth = 1;
        g.insets = new Insets(6, 0, 6, 8);
        g.gridy = 2;
        g.gridx = 0;
        isi.add(new JLabel("Username"), g);
        g.gridx = 1;
        g.weightx = 1;
        isi.add(tfUsername, g);

        g.gridy = 3;
        g.gridx = 0;
        g.weightx = 0;
        isi.add(new JLabel("Password"), g);
        g.gridx = 1;
        g.weightx = 1;
        isi.add(pfPassword, g);

        JPanel tombol = new JPanel(new GridLayout(1, 2, 10, 0));
        JButton btnLogin = new JButton("Login");
        JButton btnRegister = new JButton("Register");
        btnLogin.setBackground(UiUtil.BRAND);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setOpaque(true);
        tombol.add(btnLogin);
        tombol.add(btnRegister);
        g.gridy = 4;
        g.gridx = 0;
        g.gridwidth = 2;
        g.insets = new Insets(22, 0, 0, 0);
        isi.add(tombol, g);

        setContentPane(isi);
        getRootPane().setDefaultButton(btnLogin);
        btnLogin.addActionListener(e -> login());
        btnRegister.addActionListener(e -> register());
    }

    private void login() {
        String username = tfUsername.getText().trim();
        String password = new String(pfPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            UiUtil.error(this, "Username dan password wajib diisi.");
            return;
        }
        try {
            User user = userDao.login(username, password);
            if (user == null) {
                UiUtil.error(this, "Username atau password salah.");
                return;
            }
            new MainFrame(user).setVisible(true);
            dispose();
        } catch (SQLException e) {
            UiUtil.dbError(this, e);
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

        int pilihan = JOptionPane.showConfirmDialog(this, form, "Register Customer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }
        String username = tfUser.getText().trim();
        String p1 = new String(pf1.getPassword());
        String p2 = new String(pf2.getPassword());
        if (username.isEmpty() || p1.isEmpty() || p2.isEmpty()) {
            UiUtil.error(this, "Semua isian wajib diisi.");
            return;
        }
        if (username.length() < 3) {
            UiUtil.error(this, "Username minimal 3 karakter.");
            return;
        }
        if (p1.length() < 4) {
            UiUtil.error(this, "Password minimal 4 karakter.");
            return;
        }
        if (!p1.equals(p2)) {
            UiUtil.error(this, "Password dan ulangi password tidak cocok.");
            return;
        }
        try {
            if (userDao.register(username, p1)) {
                UiUtil.info(this, "Registrasi berhasil! Silakan login.");
                tfUsername.setText(username);
                pfPassword.setText("");
            } else {
                UiUtil.error(this, "Username sudah digunakan.");
            }
        } catch (SQLException e) {
            UiUtil.dbError(this, e);
        }
    }
}
