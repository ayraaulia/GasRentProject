package gasrent.model;

import gasrent.util.Util;

public class BayarTransfer implements Pembayaran {
    public String getNama() { return "Transfer"; }

    public String bayar(double jumlah) {
        return "Silakan transfer " + Util.rupiah(jumlah) + " ke rekening 123-456-789 (GasRent).";
    }
}
