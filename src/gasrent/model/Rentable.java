package gasrent.model;

/** Kontrak untuk objek yang bisa disewa. */
public interface Rentable {
    boolean isTersedia();

    void sewa();

    void kembalikan();
}
