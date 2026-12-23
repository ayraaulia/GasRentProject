package gasrent.model;
// IMPLEMENTS: BayarTransfer implements Pembayaran
import gasrent.util.Util;

public class BayarTransfer implements Pembayaran {
    public String getNama() { return "Transfer"; }

    public String bayar(double jumlah) {
        return "Silakan transfer " + Util.rupiah(jumlah) + " ke rekening 123-456-789 (GasRent).";
    }
}
