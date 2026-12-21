package gasrent.model;

// INHERITANCE: Mobil extends Kendaraan
public class Mobil extends Kendaraan {
    private static final double ASURANSI = 0.05; // 5% dari biaya sewa
    private static final double DENDA_PER_JAM = 25_000;

    public Mobil(int id, String plat, String merk, double tarif, Status status) {
        super(id, plat, merk, tarif, status);
    }

    @Override
    public double hitungTarif(int hari) {
        return getTarifDasar() * hari * (1 + ASURANSI);
    }

    @Override
    public double hitungDenda(int jamTerlambat) {
        return jamTerlambat * DENDA_PER_JAM;
    }

    @Override
    public String getJenis() { return "MOBIL"; }

    @Override
    public String getKeterangan() { return "Tarif harian + asuransi 5%"; }
}
