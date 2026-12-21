package gasrent.model;

// ABSTRACT CLASS + INHERITANCE: class induk untuk Motor, Mobil, dan Van
public abstract class Kendaraan {
    public enum Status { TERSEDIA, DISEWA, MAINTENANCE }

    private int id;
    private final String plat;
    private final String merk;
    private final double tarifDasar;
    private Status status;

    public Kendaraan(int id, String plat, String merk, double tarifDasar, Status status) {
        this.id = id;
        this.plat = plat;
        this.merk = merk;
        this.tarifDasar = tarifDasar;
        this.status = status;
    }

    // Method abstrak: wajib di-override tiap subclass (POLYMORPHISM)
    public abstract double hitungTarif(int hari);

    public abstract double hitungDenda(int jamTerlambat);

    public abstract String getJenis();

    public abstract String getKeterangan();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getPlat() { return plat; }
    public String getMerk() { return merk; }
    public double getTarifDasar() { return tarifDasar; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    /** Membuat objek Motor/Mobil/Van sesuai jenis yang tersimpan di database. */
    public static Kendaraan buat(int id, String jenis, String plat, String merk, double tarif, Status status) {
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

    @Override
    public String toString() {
        return plat + " - " + merk;
    }
}
