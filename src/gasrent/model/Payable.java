package gasrent.model;

/** Kontrak untuk objek yang bisa dibayar. */
public interface Payable {
    double hitungTotal();

    boolean bayar();
}
