# SIKOS - Sistem Informasi Manajemen Kos-Kosan

Project desktop Java Swing menggunakan NetBeans (Java with Ant) dan MySQL.

## Struktur source code

```text
src/
└── sikos/
    ├── Main.java
    ├── config/
    │   └── DB.java
    ├── controller/
    │   ├── TagihanController.java
    │   └── PembayaranController.java
    ├── model/
    │   ├── Kamar.java
    │   ├── Penyewa.java
    │   ├── Sewa.java
    │   ├── Tagihan.java
    │   └── Pembayaran.java
    └── view/
        ├── DashboardPanel.java
        ├── MasterDataPanel.java
        ├── RentalPanel.java
        ├── BillingPanel.java
        ├── PaymentPanel.java
        └── ReportPanel.java
```

## Fitur yang tersedia

- Dashboard: jumlah kamar, kamar terisi, kamar kosong, pemasukan bulan ini.
- Data kamar: tambah, ubah, hapus, dan tampil data.
- Data penyewa: tambah, ubah, hapus, dan tampil data.
- Penyewaan: check-in dan check-out, serta pemeriksaan kamar/penyewa yang masih aktif.
- Tagihan: membuat tagihan bulanan dengan jatuh tempo mengikuti tanggal masuk.
- Pembayaran: pembayaran harus lunas, metode Cash atau Transfer.
- Laporan: riwayat pembayaran.
- Bukti pembayaran: pratinjau dan cetak bukti pembayaran lunas dari tab Pembayaran.
- Notifikasi jatuh tempo: daftar tagihan terlambat dan tagihan yang jatuh tempo dalam 7 hari.
- Riwayat penyewaan: seluruh penyewaan aktif/selesai dengan pencarian berdasarkan kamar atau nama penyewa.

## Cara menjalankan

1. Jalankan MySQL dari XAMPP.
2. Buka phpMyAdmin dan import `database/sikos_db.sql`.
3. Buka folder project `SIKOS` melalui NetBeans.
4. Unduh MySQL Connector/J dari https://dev.mysql.com/downloads/connector/j/
5. Letakkan file JAR Connector/J di folder `lib` dan ubah namanya menjadi `mysql-connector-j.jar`.
6. Di NetBeans, klik kanan **Libraries** → **Add JAR/Folder**, lalu pilih file JAR tersebut.
7. Jika konfigurasi MySQL berbeda, sesuaikan URL, USER, dan PASS pada `src/sikos/config/DB.java`.
8. Klik **Clean and Build**, lalu **Run**.

## Catatan

- Ini aplikasi desktop Java Swing. Apache tidak diperlukan untuk menjalankan aplikasinya; XAMPP MySQL digunakan sebagai server database dan phpMyAdmin untuk import SQL.
- Package `model` berisi representasi data tabel, `controller` berisi aturan bisnis sederhana, `view` berisi panel GUI, dan `config` berisi koneksi database.
- Kode telah diperiksa dengan kompilasi `javac` lokal. Pengujian integrasi dengan server MySQL dan Connector/J tetap perlu dilakukan di komputer pengguna.
- Belum ada form login admin aktif. Tabel admin di database disediakan, tetapi autentikasi belum diimplementasikan.
