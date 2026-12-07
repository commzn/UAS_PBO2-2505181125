CREATE DATABASE IF NOT EXISTS sikos_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sikos_db;

CREATE TABLE IF NOT EXISTS admin (
  id_admin INT AUTO_INCREMENT PRIMARY KEY,
  nama_admin VARCHAR(100) NOT NULL,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS kamar (
  id_kamar INT AUTO_INCREMENT PRIMARY KEY,
  nomor_kamar VARCHAR(10) NOT NULL UNIQUE,
  tipe_kamar ENUM('AC','Non-AC') NOT NULL,
  harga_sewa DECIMAL(12,2) NOT NULL,
  fasilitas TEXT,
  CHECK (harga_sewa > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS penyewa (
  id_penyewa INT AUTO_INCREMENT PRIMARY KEY,
  nama_lengkap VARCHAR(100) NOT NULL,
  no_hp VARCHAR(20) NOT NULL,
  asal_instansi VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sewa (
  id_sewa INT AUTO_INCREMENT PRIMARY KEY,
  id_kamar INT NOT NULL,
  id_penyewa INT NOT NULL,
  tanggal_masuk DATE NOT NULL,
  tanggal_keluar DATE NULL,
  status_sewa ENUM('Aktif','Selesai') NOT NULL DEFAULT 'Aktif',
  CONSTRAINT fk_sewa_kamar FOREIGN KEY (id_kamar) REFERENCES kamar(id_kamar),
  CONSTRAINT fk_sewa_penyewa FOREIGN KEY (id_penyewa) REFERENCES penyewa(id_penyewa),
  CHECK (tanggal_keluar IS NULL OR tanggal_keluar >= tanggal_masuk),
  INDEX idx_sewa_status_kamar (id_kamar,status_sewa)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tagihan (
  id_tagihan INT AUTO_INCREMENT PRIMARY KEY,
  id_sewa INT NOT NULL,
  bulan_tagihan DATE NOT NULL,
  jumlah_tagihan DECIMAL(12,2) NOT NULL,
  tanggal_jatuh_tempo DATE NOT NULL,
  status_tagihan ENUM('Lunas','Belum Lunas') NOT NULL DEFAULT 'Belum Lunas',
  CONSTRAINT fk_tagihan_sewa FOREIGN KEY (id_sewa) REFERENCES sewa(id_sewa),
  UNIQUE KEY uq_tagihan_periode (id_sewa,bulan_tagihan),
  CHECK (jumlah_tagihan > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pembayaran (
  id_pembayaran INT AUTO_INCREMENT PRIMARY KEY,
  id_tagihan INT NOT NULL UNIQUE,
  tanggal_bayar DATE NOT NULL,
  jumlah_bayar DECIMAL(12,2) NOT NULL,
  metode_bayar ENUM('Cash','Transfer') NOT NULL,
  CONSTRAINT fk_bayar_tagihan FOREIGN KEY (id_tagihan) REFERENCES tagihan(id_tagihan),
  CHECK (jumlah_bayar > 0)
) ENGINE=InnoDB;

-- Login awal: username admin, password admin123
-- Hash BCrypt untuk password admin123
INSERT IGNORE INTO admin(nama_admin,username,password_hash)
VALUES ('Administrator','admin',
'$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy');

-- Contoh data kamar
INSERT IGNORE INTO kamar(nomor_kamar,tipe_kamar,harga_sewa,fasilitas) VALUES
('A01','AC',1200000,'Kasur, lemari, kamar mandi dalam'),
('A02','Non-AC',800000,'Kasur, lemari'),
('A03','AC',1200000,'Kasur, lemari, meja belajar'),
('B01','Non-AC',800000,'Kasur, lemari'),
('B02','AC',1200000,'Kasur, lemari, kamar mandi dalam');
