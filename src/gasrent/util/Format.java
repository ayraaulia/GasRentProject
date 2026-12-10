package gasrent.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Pemformat tampilan: rupiah, tanggal, dan sisa waktu. */
public final class Format {
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final DecimalFormat RUPIAH;

    static {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols();
        simbol.setGroupingSeparator('.');
        simbol.setDecimalSeparator(',');
        RUPIAH = new DecimalFormat("#,##0", simbol);
    }

    private Format() {
    }

    public static synchronized String rupiah(double nilai) {
        return "Rp " + RUPIAH.format(Math.round(nilai));
    }

    public static String waktu(LocalDateTime t) {
        return t == null ? "-" : t.format(WAKTU);
    }

    /** Contoh keluaran: "1 hari 05:30:00". */
    public static String durasi(long detik) {
        long hari = detik / 86400;
        long jam = (detik % 86400) / 3600;
        long menit = (detik % 3600) / 60;
        long sisa = detik % 60;
        return String.format("%d hari %02d:%02d:%02d", hari, jam, menit, sisa);
    }
}
