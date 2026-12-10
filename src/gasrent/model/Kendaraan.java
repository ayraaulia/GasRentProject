package gasrent.model;

/** Kelas abstrak untuk semua jenis kendaraan. Cara hitung tarif dan denda ditentukan oleh subclass. */
public abstract class Kendaraan implements Rentable {
    public enum Status { TERSEDIA, DISEWA, MAINTENANCE }

    protected int id;
    protected String plat;
    protected String merk;
    protected double tarifDasar;
    protected Status status;

    protected Kendaraan(int id, String plat, String merk, double tarifDasar, Status status) {
        this.id = id;
        this.plat = plat;
        this.merk = merk;
        this.tarifDasar = tarifDasar;
        this.status = status;
    }

    public abstract String getJenis();

    /** Biaya sewa untuk sejumlah hari (method abstract, di-override tiap subclass). */
    public abstract double hitungTarif(int hari);

    /** Denda untuk sejumlah jam keterlambatan (method abstract, di-override tiap subclass). */
    public abstract double hitungDenda(int jamTerlambat);

    public abstract String getCatatanTarif();

    /** Overloading: biaya sewa dengan pilihan supir. Secara bawaan pilihan supir diabaikan. */
    public double hitungTarif(int hari, boolean denganSupir) {
        return hitungTarif(hari);
    }

    public boolean supirOpsional() {
        return false;
    }

    public boolean supirWajib() {
        return false;
    }

    @Override
    public boolean isTersedia() {
        return status == Status.TERSEDIA;
    }

    @Override
    public void sewa() {
        if (!isTersedia()) {
            throw new IllegalStateException("Kendaraan " + plat + " tidak tersedia.");
        }
        status = Status.DISEWA;
    }

    @Override
    public void kembalikan() {
        status = Status.TERSEDIA;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPlat() {
        return plat;
    }

    public String getMerk() {
        return merk;
    }

    public double getTarifDasar() {
        return tarifDasar;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return plat + " - " + merk;
    }
}
