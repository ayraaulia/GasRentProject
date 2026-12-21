package gasrent.model;

import gasrent.util.Util;

public class BayarEWallet implements Pembayaran {
    public String getNama() { return "E-Wallet"; }

    public String bayar(double jumlah) {
        return "Pembayaran E-WALLET " + Util.rupiah(jumlah) + " berhasil diproses.";
    }
}
