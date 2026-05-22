# Tugas 9 - GUI Java

**Nama:** Robi Rizki Permana  
**NRP:** 152024141

## Deskripsi

Project ini merupakan aplikasi GUI Java berbasis Swing untuk tugas 9. Aplikasi ini berisi fitur kalkulator dan manajemen data mahasiswa dengan koneksi ke PostgreSQL.

## Fitur Utama

- Antarmuka desktop menggunakan Java Swing
- Tema gelap pada tampilan aplikasi
- Kalkulator sederhana
- CRUD data mahasiswa
- Koneksi ke database PostgreSQL
- Pencarian data pada tabel

## Teknologi

- Java
- Swing
- Maven
- PostgreSQL

## Cara Menjalankan

1. Pastikan Java dan PostgreSQL sudah terpasang.
2. Jalankan aplikasi dari IDE atau gunakan file `run.bat`.
3. Isi konfigurasi koneksi database pada panel CRUD.
4. Klik tombol **Connect** untuk memulai akses database.

## Struktur Proyek

- `src/main/java/com/robi/app/MainApp.java`
- `src/main/java/com/robi/app/CalculatorPanel.java`
- `src/main/java/com/robi/app/CrudPanel.java`
- `src/main/java/com/robi/app/DatabaseManager.java`
- `src/main/java/com/robi/app/Theme.java`

## Catatan

Pastikan database PostgreSQL sudah memiliki tabel yang dibutuhkan agar fitur CRUD dapat berjalan dengan benar.
