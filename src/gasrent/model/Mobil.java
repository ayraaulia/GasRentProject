package gasrent.model;

public class Mobil extends Kendaraan {
    public static final double ASURANSI = 0.05;
    public static final double BIAYA_SUPIR_HARIAN = 150_000;
    public static final double DENDA_PER_JAM = 25_000;

    public Mobil(int id, String plat, String merk, double tarifDasar, Status status) {
        super(id, plat, merk, tarifDasar, status);
    }

    @Override
    public String getJenis() {
        return "MOBIL";
    }

    @Override
    public double hitungTarif(int hari) {
        return tarifDasar * hari * (1 + ASURANSI);
    }

    @Override
    public double hitungTarif(int hari, boolean denganSupir) {
        double total = hitungTarif(hari);
        return denganSupir ? total + BIAYA_SUPIR_HARIAN * hari : total;
    }

    @Override
    public double hitungDenda(int jamTerlambat) {
        return jamTerlambat * DENDA_PER_JAM;
    }

    @Override
    public boolean supirOpsional() {
        return true;
    }

    @Override
    public String getCatatanTarif() {
        return "Tarif harian + asuransi 5% (supir opsional)";
    }
}
