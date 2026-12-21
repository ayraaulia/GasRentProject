package gasrent.model;

// INTERFACE: kontrak untuk semua metode pembayaran
public interface Pembayaran {
    String getNama();

    String bayar(double jumlah);
}
