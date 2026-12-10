package gasrent.thread;

import gasrent.dao.TransaksiDAO;
import gasrent.model.Transaksi;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;

/**
 * Satu thread pengelola yang memantau semua rental aktif milik pengguna.
 * Setiap detik thread ini memeriksa sisa waktu, menandai rental yang terlambat, lalu meminta
 * tampilan diperbarui lewat SwingUtilities.invokeLater().
 */
public class RentalMonitor implements Runnable {
    private final MonitorListener listener;
    private final TransaksiDAO dao = new TransaksiDAO();
    private volatile List<Transaksi> daftar = new ArrayList<>();
    private volatile boolean berjalan = false;
    private Thread thread;

    public RentalMonitor(MonitorListener listener) {
        this.listener = listener;
    }

    /** Mengganti daftar rental yang dipantau (disalin agar aman dibaca dari thread ini). */
    public void setDaftar(List<Transaksi> baru) {
        daftar = new ArrayList<>(baru);
    }

    public synchronized void start() {
        if (berjalan) {
            return;
        }
        berjalan = true;
        thread = new Thread(this, "RentalMonitor");
        thread.setDaemon(true);
        thread.start();
    }

    public synchronized void stop() {
        berjalan = false;
        if (thread != null) {
            thread.interrupt();
        }
    }

    @Override
    public void run() {
        while (berjalan) {
            LocalDateTime sekarang = LocalDateTime.now();
            for (Transaksi t : daftar) {
                if (t.refresh(sekarang)) {
                    try {
                        dao.tandaiTerlambat(t.getId());
                    } catch (SQLException e) {
                        System.err.println("Gagal menyimpan status terlambat: " + e.getMessage());
                    }
                    SwingUtilities.invokeLater(() -> listener.onTerlambat(t));
                }
            }
            SwingUtilities.invokeLater(listener::onTick);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
