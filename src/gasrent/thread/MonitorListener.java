package gasrent.thread;

import gasrent.model.Transaksi;

/** Penerima pembaruan dari RentalMonitor. Kedua method dipanggil di Event Dispatch Thread (aman untuk Swing). */
public interface MonitorListener {
    /** Dipanggil tiap detik agar tampilan memperbarui sisa waktu dan denda. */
    void onTick();

    /** Dipanggil sekali ketika sebuah rental baru saja melewati batas waktu. */
    void onTerlambat(Transaksi transaksi);
}
