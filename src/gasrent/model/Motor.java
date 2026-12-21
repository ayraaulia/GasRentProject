package gasrent.model;

// INHERITANCE: Motor extends Kendaraan
public class Motor extends Kendaraan {
    private static final double DENDA_PER_JAM = 10_000;

    public Motor(int id, String plat, String merk, double tarif, Status status) {
        super(id, plat, merk, tarif, status);
    }

    @Override
    public double hitungTarif(int hari) {
        return getTarifDasar() * hari;
    }

    @Override
    public double hitungDenda(int jamTerlambat) {
        return jamTerlambat * DENDA_PER_JAM;
    }

    @Override
    public String getJenis() { return "MOTOR"; }

    @Override
    public String getKeterangan() { return "Tarif harian"; }
}
