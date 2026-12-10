package gasrent;

import gasrent.ui.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Titik masuk aplikasi GasRent. */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // tetap pakai tampilan bawaan Swing
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
