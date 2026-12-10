package gasrent.model;

import java.io.IOException;

/** Kontrak untuk objek yang bisa dicetak sebagai struk. */
public interface Printable {
    /** Mencetak struk ke file teks dan mengembalikan lokasi file. */
    String cetakStruk() throws IOException;
}
