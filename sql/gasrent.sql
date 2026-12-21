-- ============================================================
--  GasRent - skema database dan data awal
--  Cara pakai: XAMPP > Start MySQL > phpMyAdmin > Import file ini
-- ============================================================
CREATE DATABASE IF NOT EXISTS gasrent CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE gasrent;

DROP TABLE IF EXISTS transaksi;
DROP TABLE IF EXISTS kendaraan;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(50) NOT NULL UNIQUE,
    password  CHAR(64)    NOT NULL,            -- hash SHA-256
    role      ENUM('ADMIN','CUSTOMER') NOT NULL DEFAULT 'CUSTOMER'
) ENGINE=InnoDB;

CREATE TABLE kendaraan (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    plat          VARCHAR(15)  NOT NULL UNIQUE,
    merk          VARCHAR(50)  NOT NULL,
    jenis         ENUM('MOTOR','MOBIL','VAN') NOT NULL,
    tarif_harian  DECIMAL(12,2) NOT NULL,
    status        ENUM('TERSEDIA','DISEWA','MAINTENANCE') NOT NULL DEFAULT 'TERSEDIA'
) ENGINE=InnoDB;

CREATE TABLE transaksi (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT NOT NULL,
    nama_penyewa   VARCHAR(80) NULL,
    kendaraan_id   INT NOT NULL,
    waktu_mulai    DATETIME(3) NOT NULL,
    durasi_jam     INT NOT NULL,
    waktu_kembali  DATETIME(3) NULL,
    biaya_sewa     DECIMAL(14,2) NOT NULL,
    denda          DECIMAL(14,2) NOT NULL DEFAULT 0,
    total_biaya    DECIMAL(14,2) NOT NULL DEFAULT 0,
    metode         VARCHAR(20) NULL,                -- Tunai / Transfer / E-Wallet
    status         ENUM('AKTIF','TERLAMBAT','SELESAI') NOT NULL DEFAULT 'AKTIF',
    CONSTRAINT fk_transaksi_user      FOREIGN KEY (user_id)      REFERENCES users(id),
    CONSTRAINT fk_transaksi_kendaraan FOREIGN KEY (kendaraan_id) REFERENCES kendaraan(id)
) ENGINE=InnoDB;

-- Akun awal: admin / admin123  dan  customer1 / customer123
INSERT INTO users (username, password, role) VALUES
 ('admin',     '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN'),
 ('customer1', 'b041c0aeb35bb0fa4aa668ca5a920b590196fdaf9a00eb852c9b7f4d123cc6d6',  'CUSTOMER');

INSERT INTO kendaraan (plat, merk, jenis, tarif_harian, status) VALUES
 ('DR 1234 AB', 'Honda Beat',       'MOTOR',  80000, 'TERSEDIA'),
 ('DR 2345 CD', 'Yamaha NMAX',      'MOTOR', 120000, 'TERSEDIA'),
 ('DR 3456 EF', 'Honda Vario',      'MOTOR',  90000, 'TERSEDIA'),
 ('DR 4567 GH', 'Toyota Avanza',    'MOBIL', 350000, 'TERSEDIA'),
 ('DR 5678 IJ', 'Daihatsu Xenia',   'MOBIL', 330000, 'TERSEDIA'),
 ('DR 6789 KL', 'Honda Brio',       'MOBIL', 300000, 'TERSEDIA'),
 ('DR 7890 MN', 'Toyota Hiace',     'VAN',   700000, 'TERSEDIA'),
 ('DR 8901 OP', 'Isuzu Elf',        'VAN',   650000, 'TERSEDIA');
