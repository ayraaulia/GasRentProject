package gasrent.model;

/** Membuat objek Motor, Mobil, atau Van sesuai jenis yang tersimpan di database. */
public final class KendaraanFactory {
    private KendaraanFactory() {
    }

    public static Kendaraan buat(int id, String jenis, String plat, String merk, double tarif,
            Kendaraan.Status status) {
        switch (jenis.toUpperCase()) {
            case "MOTOR":
                return new Motor(id, plat, merk, tarif, status);
            case "MOBIL":
                return new Mobil(id, plat, merk, tarif, status);
            case "VAN":
                return new Van(id, plat, merk, tarif, status);
            default:
                throw new IllegalArgumentException("Jenis kendaraan tidak dikenal: " + jenis);
        }
    }
}
