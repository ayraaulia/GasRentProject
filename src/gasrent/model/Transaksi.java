package gasrent.model;

import gasrent.util.Util;

import java.time.LocalDateTime;

/** Satu transaksi sewa: menyimpan data sewa, menghitung sisa waktu (countdown), denda, dan struk. */
public class Transaksi {
    public enum Status { AKTIF, TERLAMBAT, SELESAI }

    private int id;
    private final int userId;
    private final String namaCustomer;
    private final Kendaraan kendaraan;
    private final int durasiHari;
    private final LocalDateTime waktuMulai;
    private LocalDateTime waktuKembali;
    private final double biayaSewa;
    private double denda;
    private double totalBiaya;
    private String metode;
    private volatile Status status;

    public Transaksi(int id, int userId, String namaCustomer, Kendaraan kendaraan, int durasiHari,
            LocalDateTime waktuMulai, LocalDateTime waktuKembali, double biayaSewa, double denda,
            double totalBiaya, String metode, Status status) {
        this.id = id;
        this.userId = userId;
        this.namaCustomer = namaCustomer;
        this.kendaraan = kendaraan;
        this.durasiHari = durasiHari;
        this.waktuMulai = waktuMulai;
        this.waktuKembali = waktuKembali;
        this.biayaSewa = biayaSewa;
        this.denda = denda;
        this.totalBiaya = totalBiaya;
        this.metode = metode;
        this.status = status;
    }

    /** Transaksi baru saat booking. Biaya sewa dihitung oleh objek kendaraan (POLYMORPHISM). */
    public static Transaksi baru(int userId, String namaCustomer, Kendaraan kendaraan, int hari,
            LocalDateTime mulai) {
        return new Transaksi(0, userId, namaCustomer, kendaraan, hari, mulai, null,
                kendaraan.hitungTarif(hari), 0, 0, null, Status.AKTIF);
    }

    // ---------- countdown dan denda ----------

    public int getDurasiJam() {
        return durasiHari * 24;
    }

    /** Sisa waktu sewa dalam detik (negatif bila sudah lewat batas). */
    public long sisaDetik(LocalDateTime sekarang) {
        return getDurasiJam() * 3600L - Util.detikBerlalu(waktuMulai, sekarang);
    }

    /** Jam keterlambatan; jam yang sudah dimulai dihitung penuh. */
    public int jamTerlambat(LocalDateTime sekarang) {
        long sisa = sisaDetik(sekarang);
        return sisa >= 0 ? 0 : (int) ((-sisa + 3599) / 3600);
    }

    public double dendaBerjalan(LocalDateTime sekarang) {
        return kendaraan.hitungDenda(jamTerlambat(sekarang));
    }

    public double hitungTotal(LocalDateTime sekarang) {
        return biayaSewa + dendaBerjalan(sekarang);
    }

    public LocalDateTime getBatasKembaliNyata() {
        return Util.batasNyata(waktuMulai, getDurasiJam());
    }

    /** Dipanggil RentalMonitor. Mengembalikan true bila status baru saja berubah menjadi TERLAMBAT. */
    public boolean refresh(LocalDateTime sekarang) {
        if (status == Status.AKTIF && sisaDetik(sekarang) < 0) {
            status = Status.TERLAMBAT;
            return true;
        }
        return false;
    }

    // ---------- pengembalian dan pembayaran ----------

    /** Menyelesaikan transaksi dengan metode pembayaran pilihan; mengembalikan pesan dari metode tersebut. */
    public String bayar(Pembayaran pembayaran, LocalDateTime kembali) {
        if (status == Status.SELESAI) {
            throw new IllegalStateException("Transaksi sudah selesai.");
        }
        waktuKembali = kembali;
        denda = dendaBerjalan(kembali);
        totalBiaya = biayaSewa + denda;
        metode = pembayaran.getNama();
        status = Status.SELESAI;
        kendaraan.setStatus(Kendaraan.Status.TERSEDIA);
        return pembayaran.bayar(totalBiaya);
    }

    public String buatStruk() {
        if (status != Status.SELESAI) {
            throw new IllegalStateException("Struk hanya untuk transaksi yang sudah selesai.");
        }
        double dendaPerJam = kendaraan.hitungDenda(1);
        int jam = dendaPerJam > 0 ? (int) Math.round(denda / dendaPerJam) : 0;
        String garis = "==========================================\n";
        String pemisah = "------------------------------------------\n";
        StringBuilder sb = new StringBuilder();
        sb.append(garis);
        sb.append("          STRUK RENTAL GASRENT\n");
        sb.append(garis);
        sb.append(String.format("%-14s: %s%n", "No. Transaksi", getKode()));
        sb.append(String.format("%-14s: %s%n", "Customer", namaCustomer));
        sb.append(String.format("%-14s: %s (%s)%n", "Kendaraan", kendaraan, kendaraan.getJenis()));
        sb.append(String.format("%-14s: %s%n", "Mulai", Util.waktu(waktuMulai)));
        sb.append(String.format("%-14s: %s%n", "Kembali", Util.waktu(waktuKembali)));
        sb.append(String.format("%-14s: %d hari%n", "Durasi sewa", durasiHari));
        sb.append(String.format("%-14s: %s%n", "Metode bayar", metode));
        sb.append(pemisah);
        sb.append(String.format("%-14s: %s%n", "Biaya sewa", Util.rupiah(biayaSewa)));
        sb.append(String.format("%-14s: %d jam%n", "Terlambat", jam));
        sb.append(String.format("%-14s: %s%n", "Denda", Util.rupiah(denda)));
        sb.append(pemisah);
        sb.append(String.format("%-14s: %s%n", "TOTAL", Util.rupiah(totalBiaya)));
        sb.append(garis);
        sb.append("   Terima kasih telah menyewa di GasRent!\n");
        return sb.toString();
    }

    // ---------- getter ----------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getKode() { return String.format("GR%06d", id); }
    public int getUserId() { return userId; }
    public String getNamaCustomer() { return namaCustomer; }
    public Kendaraan getKendaraan() { return kendaraan; }
    public int getDurasiHari() { return durasiHari; }
    public LocalDateTime getWaktuMulai() { return waktuMulai; }
    public LocalDateTime getWaktuKembali() { return waktuKembali; }
    public double getBiayaSewa() { return biayaSewa; }
    public double getDenda() { return denda; }
    public double getTotalBiaya() { return totalBiaya; }
    public String getMetode() { return metode; }
    public Status getStatus() { return status; }
}
