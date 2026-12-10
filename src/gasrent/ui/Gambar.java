package gasrent.ui;

import java.awt.Image;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

/** Memuat gambar dari folder assets/. Bila file tidak ditemukan, hasilnya null dan aplikasi tetap berjalan. */
final class Gambar {
    private static final Map<String, Image> ASLI = new HashMap<>();
    private static final Map<String, ImageIcon> IKON = new HashMap<>();

    private Gambar() {
    }

    static synchronized Image muat(String nama) {
        if (ASLI.containsKey(nama)) {
            return ASLI.get(nama);
        }
        Image gambar = null;
        File file = new File("assets", nama);
        if (file.isFile()) {
            gambar = new ImageIcon(file.getPath()).getImage();
        } else {
            URL url = Gambar.class.getResource("/assets/" + nama);
            if (url != null) {
                gambar = new ImageIcon(url).getImage();
            }
        }
        ASLI.put(nama, gambar);
        return gambar;
    }

    /** Ikon yang diskalakan agar muat di kotak lebar x tinggi dengan proporsi tetap. */
    static synchronized ImageIcon ikon(String nama, int lebar, int tinggi) {
        String kunci = nama + "@" + lebar + "x" + tinggi;
        if (IKON.containsKey(kunci)) {
            return IKON.get(kunci);
        }
        ImageIcon hasil = null;
        Image asli = muat(nama);
        if (asli != null && asli.getWidth(null) > 0 && asli.getHeight(null) > 0) {
            double skala = Math.min((double) lebar / asli.getWidth(null), (double) tinggi / asli.getHeight(null));
            int w = Math.max(1, (int) Math.round(asli.getWidth(null) * skala));
            int h = Math.max(1, (int) Math.round(asli.getHeight(null) * skala));
            hasil = new ImageIcon(asli.getScaledInstance(w, h, Image.SCALE_SMOOTH));
        }
        IKON.put(kunci, hasil);
        return hasil;
    }

    static ImageIcon ikonJenis(String jenis, int lebar, int tinggi) {
        switch (jenis) {
            case "MOTOR":
                return ikon("motor.png", lebar, tinggi);
            case "MOBIL":
                return ikon("mobil.png", lebar, tinggi);
            case "VAN":
                return ikon("van.png", lebar, tinggi);
            default:
                return null;
        }
    }
}
