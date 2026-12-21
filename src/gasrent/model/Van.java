package gasrent.model;

// INHERITANCE: Van extends Kendaraan
public class Van extends Kendaraan {
    private static final double BIAYA_DRIVER_HARIAN = 150_000; // driver wajib
    private static final double DENDA_PER_JAM = 40_000;

    public Van(int id, String plat, String merk, double tarif, Status status) {
        super(id, plat, merk, tarif, status);
    }

    @Override
    public double hitungTarif(int hari) {
        return (getTarifDasar() + BIAYA_DRIVER_HARIAN) * hari;
    }

    @Override
    public double hitungDenda(int jamTerlambat) {
        return jamTerlambat * DENDA_PER_JAM;
    }

    @Override
    public String getJenis() { return "VAN"; }

    @Override
    public String getKeterangan() { return "Tarif harian + driver Rp 150.000/hari"; }
}
