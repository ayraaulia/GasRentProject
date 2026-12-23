# GasRent: Sistem Rental Kendaraan dengan Countdown Durasi dan Denda Otomatis Berbasis Java

GasRent adalah aplikasi desktop untuk mengelola penyewaan kendaraan. Aplikasi dibuat menggunakan **Java Swing** untuk antarmuka, **JDBC** untuk menghubungkan Java dengan database MariaDB/MySQL, dan **thread** untuk memantau waktu sewa secara berkala.

## 1. Teknologi dan persyaratan

- JDK 17 atau lebih baru.
- Visual Studio Code dengan ekstensi **Extension Pack for Java**.
- XAMPP dengan modul **MySQL** aktif.
- MariaDB JDBC Driver (`mariadb-java-client-2.7.6.jar`) di dalam folder `lib/`.

> **Catatan driver:** Pada arsip proyek ini, folder `lib/` tidak disertakan. Buat folder `lib` di dalam folder `GasRent`, lalu letakkan file `mariadb-java-client-2.7.6.jar` di sana. Kode koneksi menggunakan URL `jdbc:mariadb://localhost:3306/gasrent`, sehingga gunakan driver MariaDB.

## 2. Cara menyiapkan database

1. Buka **XAMPP Control Panel**.
2. Klik **Start** pada modul **MySQL**.
3. Buka `http://localhost/phpmyadmin`.
4. Pilih menu **Import**.
5. Pilih file `sql/gasrent.sql` dari folder proyek.
6. Klik **Import/Go** dan tunggu sampai proses selesai.

File SQL akan membuat database `gasrent`, tabel `users`, `kendaraan`, dan `transaksi`, serta memasukkan data awal.

### Akun bawaan

| Peran | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Customer | `customer1` | `customer123` |

Customer baru dapat mendaftar melalui tombol **Daftar/Register** pada halaman login.

## 3. Cara menjalankan aplikasi

1. Pastikan MySQL XAMPP sudah aktif dan database `gasrent` sudah diimpor.
2. Pastikan file `mariadb-java-client-2.7.6.jar` sudah berada di folder `lib/`.
3. Buka VS Code, lalu pilih **File → Open Folder**.
4. Pilih folder utama `GasRent` (folder yang berisi `src`, `sql`, dan `assets`).
5. Buka `src/gasrent/ui/LoginFrame.java`.
6. Jalankan method `main` dengan tombol **Run** yang muncul di atas method tersebut.

Jika VS Code belum mengenali driver, tambahkan JAR melalui Java Projects/Referenced Libraries atau konfigurasi proyek Java agar JAR di folder `lib` masuk ke classpath.

## 4. Fitur aplikasi

- Login untuk Admin dan Customer.
- Registrasi akun Customer.
- Pengelolaan dan katalog kendaraan untuk jenis Motor, Mobil, dan Van.
- Penyewaan kendaraan berdasarkan durasi.
- Countdown sisa waktu sewa.
- Pemantauan keterlambatan dan perhitungan denda otomatis.
- Pengembalian kendaraan dan pembayaran melalui Tunai, Transfer, atau E-Wallet.
- Riwayat transaksi dan pencetakan struk.
- Laporan untuk Admin.

## 5. Mode countdown dan demo

Countdown dihitung berdasarkan durasi sewa yang dipilih. Pengaturan waktu simulasi berada di `src/gasrent/util/Util.java`:

- **Mode demo aktif (`demo = true`)**: 1 detik waktu nyata dihitung sebagai 1 jam waktu sewa. Mode ini mempercepat countdown agar keterlambatan dan denda dapat diperlihatkan saat demonstrasi.
- **Mode normal (`demo = false`)**: waktu sewa berjalan sesuai waktu sebenarnya.

Untuk mengubah mode, sesuaikan nilai awal variabel `demo` pada class `Util`. Countdown ditampilkan pada bagian transaksi aktif.

## 6. Struktur proyek

Proyek ini memiliki **21 file Java** yang dibagi ke dalam **5 paket/modul** berikut.

```text
GasRent/
├── sql/
│   └── gasrent.sql
├── assets/
│   ├── logo.png
│   ├── icon.png
│   ├── icon_header.png
│   ├── motor.png
│   ├── mobil.png
│   ├── van.png
│   └── src/                 sumber gambar SVG
└── src/
    └── gasrent/
        ├── model/           (10 file)
        │   ├── Kendaraan.java
        │   ├── Motor.java
        │   ├── Mobil.java
        │   ├── Van.java
        │   ├── User.java
        │   ├── Transaksi.java
        │   ├── Pembayaran.java
        │   ├── BayarTunai.java
        │   ├── BayarTransfer.java
        │   └── BayarEWallet.java
        ├── dao/             (3 file)
        │   ├── DatabaseConnection.java
        │   ├── KendaraanDAO.java
        │   └── TransaksiDAO.java
        ├── thread/          (1 file)
        │   └── RentalMonitor.java
        ├── util/            (1 file)
        │   └── Util.java
        └── ui/              (6 file)
            ├── LoginFrame.java
            ├── MainFrame.java
            ├── KendaraanPanel.java
            ├── TransaksiPanel.java
            ├── LaporanPanel.java
            └── Tema.java
```

### Ringkasan jumlah file Java

| Paket/Modul | Jumlah file |
|---|---:|
| `model` | 10 |
| `dao` | 3 |
| `thread` | 1 |
| `util` | 1 |
| `ui` | 6 |
| **Total** | **21** |

## 7. Penerapan konsep PBO

| Konsep PBO | Penerapan dalam program |
|---|---|
| Abstract class | `Kendaraan` merupakan class abstrak dengan method abstrak `hitungTarif(int hari)` dan `hitungDenda(int jamTerlambat)`. |
| Inheritance | `Motor`, `Mobil`, dan `Van` mewarisi class `Kendaraan`. |
| Interface | `Pembayaran` merupakan interface yang diimplementasikan oleh `BayarTunai`, `BayarTransfer`, dan `BayarEWallet`. |
| Polymorphism | Pemanggilan `hitungTarif()` dan `hitungDenda()` melalui objek `Kendaraan` menjalankan implementasi sesuai jenis kendaraan. Objek pembayaran juga menjalankan metode `bayar()` sesuai jenis pembayarannya. |
| Encapsulation | Atribut pada class model dibuat dengan akses terbatas (`private`) dan diakses melalui method yang disediakan, seperti getter dan setter. |
| Thread | `RentalMonitor` mengimplementasikan `Runnable` dan menjalankan thread bernama `RentalMonitor` untuk memeriksa transaksi aktif setiap detik. |
| JDBC | Paket `dao` menghubungkan aplikasi dengan database serta menjalankan operasi data menggunakan JDBC. |

## 8. Penjelasan thread dan countdown

`RentalMonitor.java` bertugas memantau transaksi rental yang masih aktif. Thread berjalan di latar belakang dan memeriksa sisa waktu sewa secara berkala.

Alur sederhananya:

1. `RentalMonitor` menerima daftar transaksi aktif.
2. Thread memeriksa waktu setiap transaksi.
3. Jika waktu sewa sudah habis, status transaksi berubah menjadi `TERLAMBAT`.
4. Status keterlambatan disimpan melalui `TransaksiDAO`.
5. Tampilan Swing diperbarui menggunakan `SwingUtilities.invokeLater()` agar perubahan komponen GUI dilakukan pada Event Dispatch Thread.

Perhitungan sisa waktu dan denda berada pada class `Transaksi`, sedangkan pengaturan faktor waktu demo berada pada class `Util`.

## 9. Jika terjadi masalah

- **Gagal mengakses database:** pastikan MySQL XAMPP aktif dan file `sql/gasrent.sql` sudah diimpor.
- **Access denied:** periksa username dan password MySQL pada `src/gasrent/dao/DatabaseConnection.java`.
- **No suitable driver / No suitable driver found:** pastikan `mariadb-java-client-2.7.6.jar` tersedia di folder `lib/` dan sudah masuk ke classpath proyek.
- **Database tidak ditemukan:** pastikan nama database adalah `gasrent`.
- **Port MySQL berbeda:** sesuaikan port pada URL koneksi di `DatabaseConnection.java` (default proyek adalah `3306`).

---

**GasRent — Aplikasi Rental Kendaraan Berbasis Java**