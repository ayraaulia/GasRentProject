package gasrent.thread;

import gasrent.dao.TransaksiDAO;
import gasrent.model.Transaksi;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

// THREAD: satu thread latar belakang yang memantau semua rental aktif milik customer.
// Tiap detik: cek sisa waktu, tandai yang terlambat, lalu minta tampilan diperbarui
// lewat SwingUtilities.invokeLater() (Swing hanya boleh diubah dari Event Dispatch Thread).
public class RentalMonitor implements Runnable {
    private final Runnable onTick;                 // dipanggil tiap detik (di EDT)
    private final Consumer<Transaksi> onTerlambat; // dipanggil saat rental baru melewati batas (di EDT)
    private final TransaksiDAO dao = new TransaksiDAO();
    private volatile List<Transaksi> daftar = new ArrayList<>();
    private volatile boolean berjalan = false;
    private Thread thread;

    public RentalMonitor(Runnable onTick, Consumer<Transaksi> onTerlambat) {
        this.onTick = onTick;
        this.onTerlambat = onTerlambat;
    }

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
                    SwingUtilities.invokeLater(() -> onTerlambat.accept(t));
                }
            }
            SwingUtilities.invokeLater(onTick);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
