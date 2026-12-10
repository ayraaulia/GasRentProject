package gasrent.util;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Pengatur waktu simulasi.
 * Mode normal : 1 detik nyata = 1 detik sewa.
 * Mode demo   : 1 detik nyata = 1 jam sewa, supaya countdown dan denda bisa diamati saat presentasi.
 */
public final class SimClock {
    public static final long FAKTOR_DEMO = 3600;
    private static volatile boolean demo = true;

    private SimClock() {
    }

    public static boolean isDemo() {
        return demo;
    }

    public static void setDemo(boolean nilai) {
        demo = nilai;
    }

    /** Berapa detik waktu sewa berlalu untuk setiap 1 detik nyata. */
    public static long faktor() {
        return demo ? FAKTOR_DEMO : 1;
    }

    /** Detik waktu sewa (simulasi) yang sudah berlalu sejak waktu mulai. */
    public static long detikBerlalu(LocalDateTime mulai, LocalDateTime sekarang) {
        long ms = Duration.between(mulai, sekarang).toMillis();
        return ms * faktor() / 1000;
    }

    /** Waktu nyata saat batas pengembalian tercapai. */
    public static LocalDateTime batasNyata(LocalDateTime mulai, int durasiJam) {
        return mulai.plusSeconds(durasiJam * 3600L / faktor());
    }
}
