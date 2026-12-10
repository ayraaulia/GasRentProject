package gasrent.model;

public class Motor extends Kendaraan {
    public static final double DENDA_PER_JAM = 10_000;

    public Motor(int id, String plat, String merk, double tarifDasar, Status status) {
        super(id, plat, merk, tarifDasar, status);
    }

    @Override
    public String getJenis() {
        return "MOTOR";
    }

    @Override
    public double hitungTarif(int hari) {
        return tarifDasar * hari;
    }

    @Override
    public double hitungDenda(int jamTerlambat) {
        return jamTerlambat * DENDA_PER_JAM;
    }

    @Override
    public String getCatatanTarif() {
        return "Tarif harian";
    }
}
