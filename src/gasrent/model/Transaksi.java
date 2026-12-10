package gasrent.model;

import gasrent.util.Format;
import gasrent.util.SimClock;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

/** Satu transaksi sewa. Dapat dibayar (Payable) dan dicetak sebagai struk (Printable). */
public class Transaksi implements Payable, Printable {
    public enum Status { AKTIF, TERLAMBAT, SELESAI }

    private int id;
    private final int userId;
    private final String namaCustomer;
    private final Kendaraan kendaraan;
    private final boolean denganSupir;
    private final int durasiHari;
    private final LocalDateTime waktuMulai;
    private LocalDateTime waktuKembali;
    private final double biayaSewa;
    private double denda;
    private double totalBiaya;
    private volatile Status status;

    public Transaksi(int id, int userId, String namaCustomer, Kendaraan kendaraan, boolean denganSupir,
            int durasiHari, LocalDateTime waktuMulai, LocalDateTime waktuKembali,
            double biayaSewa, double denda, double totalBiaya, Status status) {
        this.id = id;
        this.userId = userId;
        this.namaCustomer = namaCustomer;
        this.kendaraan = kendaraan;
        this.denganSupir = denganSupir;
        this.durasiHari = durasiHari;
        this.waktuMulai = waktuMulai;
        this.waktuKembali = waktuKembali;
        this.biayaSewa = biayaSewa;
        this.denda = denda;
        this.totalBiaya = totalBiaya;
        this.status = status;
    }

    /** Membuat transaksi baru saat booking. Biaya sewa dihitung secara polymorphic oleh kendaraan. */
    public static Transaksi baru(int userId, String namaCustomer, Kendaraan kendaraan, boolean denganSupir,
            int durasiHari, LocalDateTime waktuMulai) {
        double biaya = kendaraan.hitungTarif(durasiHari, denganSupir);
        return new Transaksi(0, userId, namaCustomer, kendaraan, denganSupir, durasiHari, waktuMulai,
                null, biaya, 0, 0, Status.AKTIF);
    }

    // ---------- perhitungan waktu ----------

    public int getDurasiJam() {
        return durasiHari * 24;
    }

    /** Sisa waktu sewa dalam detik (negatif bila sudah lewat batas). */
    public long sisaDetik(LocalDateTime sekarang) {
        return getDurasiJam() * 3600L - SimClock.detikBerlalu(waktuMulai, sekarang);
    }

    /** Jam keterlambatan; setiap jam yang sudah dimulai dihitung penuh. */
    public int jamTerlambat(LocalDateTime sekarang) {
        long sisa = sisaDetik(sekarang);
        if (sisa >= 0) {
            return 0;
        }
        return (int) ((-sisa + 3599) / 3600);
    }

    public double dendaBerjalan(LocalDateTime sekarang) {
        return kendaraan.hitungDenda(jamTerlambat(sekarang));
    }

    public LocalDateTime getBatasKembaliNyata() {
        return SimClock.batasNyata(waktuMulai, getDurasiJam());
    }

    /** Dipanggil oleh RentalMonitor. Mengembalikan true jika status baru saja berubah menjadi TERLAMBAT. */
    public boolean refresh(LocalDateTime sekarang) {
        if (status == Status.AKTIF && sisaDetik(sekarang) < 0) {
            status = Status.TERLAMBAT;
            return true;
        }
        return false;
    }

    /** Menetapkan waktu pengembalian sementara (sebelum dibayar). Isi null untuk membatalkan. */
    public void tetapkanWaktuKembali(LocalDateTime waktu) {
        this.waktuKembali = waktu;
    }

    private LocalDateTime acuan() {
        return waktuKembali != null ? waktuKembali : LocalDateTime.now();
    }

    // ---------- Payable ----------

    @Override
    public double hitungTotal() {
        if (status == Status.SELESAI) {
            return totalBiaya;
        }
        return biayaSewa + dendaBerjalan(acuan());
    }

    @Override
    public boolean bayar() {
        if (status == Status.SELESAI) {
            return false;
        }
        waktuKembali = acuan();
        denda = dendaBerjalan(waktuKembali);
        totalBiaya = biayaSewa + denda;
        status = Status.SELESAI;
        kendaraan.kembalikan();
        return true;
    }

    // ---------- Printable ----------

    @Override
    public String cetakStruk() throws IOException {
        if (status != Status.SELESAI) {
            throw new IllegalStateException("Struk hanya dapat dicetak untuk transaksi yang sudah selesai.");
        }
        double dendaPerJam = kendaraan.hitungDenda(1);
        int jam = dendaPerJam > 0 ? (int) Math.round(denda / dendaPerJam) : 0;
        String garis = "=".repeat(46);
        String pemisah = "-".repeat(46);
        String nl = System.lineSeparator();
        StringBuilder sb = new StringBuilder();
        sb.append(garis).append(nl);
        sb.append("                GASRENT").append(nl);
        sb.append("        Struk Penyewaan Kendaraan").append(nl);
        sb.append(garis).append(nl);
        sb.append(String.format("%-15s: %s%n", "No. Transaksi", getKode()));
        sb.append(String.format("%-15s: %s%n", "Customer", namaCustomer));
        sb.append(String.format("%-15s: %s (%s)%n", "Kendaraan", kendaraan, kendaraan.getJenis()));
        sb.append(String.format("%-15s: %s%n", "Mulai", Format.waktu(waktuMulai)));
        sb.append(String.format("%-15s: %s%n", "Kembali", Format.waktu(waktuKembali)));
        sb.append(String.format("%-15s: %d hari%n", "Durasi sewa", durasiHari));
        sb.append(String.format("%-15s: %s%n", "Dengan supir", denganSupir ? "Ya" : "Tidak"));
        sb.append(pemisah).append(nl);
        sb.append(String.format("%-15s: %s%n", "Biaya sewa", Format.rupiah(biayaSewa)));
        sb.append(String.format("%-15s: %d jam%n", "Terlambat", jam));
        sb.append(String.format("%-15s: %s%n", "Denda", Format.rupiah(denda)));
        sb.append(pemisah).append(nl);
        sb.append(String.format("%-15s: %s%n", "TOTAL", Format.rupiah(totalBiaya)));
        sb.append(garis).append(nl);
        sb.append("   Terima kasih telah menyewa di GasRent!").append(nl);

        Path folder = Paths.get("struk");
        Files.createDirectories(folder);
        Path file = folder.resolve("STRUK-" + getKode() + ".txt");
        Files.write(file, sb.toString().getBytes(StandardCharsets.UTF_8));
        return file.toAbsolutePath().toString();
    }

    // ---------- getter ----------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return String.format("GR%06d", id);
    }

    public int getUserId() {
        return userId;
    }

    public String getNamaCustomer() {
        return namaCustomer;
    }

    public Kendaraan getKendaraan() {
        return kendaraan;
    }

    public boolean isDenganSupir() {
        return denganSupir;
    }

    public int getDurasiHari() {
        return durasiHari;
    }

    public LocalDateTime getWaktuMulai() {
        return waktuMulai;
    }

    public LocalDateTime getWaktuKembali() {
        return waktuKembali;
    }

    public double getBiayaSewa() {
        return biayaSewa;
    }

    public double getDenda() {
        return denda;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    public Status getStatus() {
        return status;
    }
}
