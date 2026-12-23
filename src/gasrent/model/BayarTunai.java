package gasrent.model;
// IMPLEMENTS: BayarTunai implements Pembayaran
import gasrent.util.Util;

public class BayarTunai implements Pembayaran {
    public String getNama() { return "Tunai"; }

    public String bayar(double jumlah) {
        return "Pembayaran TUNAI " + Util.rupiah(jumlah) + " diterima di kasir.";
    }
}
