package gasrent.model;

public class Van extends Kendaraan {
    public static final double BIAYA_DRIVER_HARIAN = 150_000;
    public static final double DENDA_PER_JAM = 40_000;

    public Van(int id, String plat, String merk, double tarifDasar, Status status) {
        super(id, plat, merk, tarifDasar, status);
    }

    @Override
    public String getJenis() {
        return "VAN";
    }

    @Override
    public double hitungTarif(int hari) {
        return (tarifDasar + BIAYA_DRIVER_HARIAN) * hari;
    }

    @Override
    public double hitungDenda(int jamTerlambat) {
        return jamTerlambat * DENDA_PER_JAM;
    }

    @Override
    public boolean supirWajib() {
        return true;
    }

    @Override
    public String getCatatanTarif() {
        return "Tarif harian + driver wajib";
    }
}
