# Bagian 2 — Antarmuka & Data (K3: Struktur Organisasi & Penggajian UNAMIN)

Bagian 2 pengganti (dibuat 8 Des 2026 sebagai cadangan, karena Bagian 2
Akbar Rasya belum jadi). UI yang dipakai: **menu konsol interaktif**,
bukan GUI Swing — sesuai keputusan kelompok 6 Des 2026.

File Bagian 1 di `src/` TIDAK diubah sama sekali
(`KomponenOrganisasi`, `Dosen`, `Staf`, `UnitOrganisasi` versi
diperbaiki, `DemoStrukturOrganisasi`, `output_demo.txt`).
File uji Bagian 3 di `test/` (`UnitOrganisasiTest.java`, 15 uji) juga
tidak diubah.

## Isi folder ini

```
bagian2/
  src/
    KomponenOrganisasi.java     - Component (Bagian 1, tidak diubah)
    Dosen.java                  - Leaf (Bagian 1, tidak diubah)
    Staf.java                   - Leaf (Bagian 1, tidak diubah)
    UnitOrganisasi.java         - Composite, versi DIPERBAIKI (Bagian 1, tidak diubah)
    DemoStrukturOrganisasi.java - Demo QueenNayr (Bagian 1, tidak diubah)
    output_demo.txt             - Output demo yang benar (Bagian 1, tidak diubah)
    DataAwal.java               - BARU: bangun pohon awal (25 simpul demo)
    PenyimpananStruktur.java    - BARU: simpan/muat berkas teks berindentasi
    MenuKonsol.java             - BARU: menu konsol interaktif (main)
  test/
    UnitOrganisasiTest.java     - 15 uji JUnit 5 Bagian 3 (tidak diubah)
  README_Bagian2.md             - file ini
  struktur_k3.txt               - contoh berkas simpanan data awal (25 baris)
```

## Cara compile & jalan (Java 17+, di laptop — mesin ini tidak punya JDK)

```bash
cd bagian2
javac -encoding UTF-8 -d out src/*.java
java -cp out MenuKonsol

# Demo Bagian 1 saja (untuk membandingkan dengan output_demo.txt):
java -cp out DemoStrukturOrganisasi

# Uji JUnit Bagian 3 (butuh junit-jupiter di classpath):
# javac -encoding UTF-8 -cp junit-platform-console-standalone.jar -d out src/*.java test/*.java
# java -jar junit-platform-console-standalone.jar -cp out --scan-classpath
```

## Cara pakai menu

Saat dijalankan, menu langsung memuat data awal (25 simpul:
11 unit + 14 pegawai, total Rp72.700.000). Ketik nomor menu,
lalu jawab pertanyaannya satu per satu (tekan Enter setiap jawaban).

```
 0  Keluar
 1  Tampilkan struktur (DFS + total pegawai & total gaji)
 2  Tambah unit baru
 3  Tambah pegawai baru (Dosen/Staf)
 4  Hapus simpul (berdasarkan nama, root tidak boleh dihapus)
 5  Pindah simpul (ke induk baru)
 6  Gabungkan unit (unit sumber ke unit tujuan)
 7  Pecah unit (sebagian anak ke unit baru)
 8  Cari simpul (BFS)
 9  Simpan ke berkas
10  Muat dari berkas
11  Muat ulang data awal (reset ke 25 simpul demo)
```

Contoh alur demo (5 operasi, seperti di DemoStrukturOrganisasi):

1. Pilih `3`, tambah Dosen "Yusri Amin, M.Kom." (Asisten Ahli,
   gaji pokok 5200000, tunjangan 1000000) di "Prodi Teknik Informatika"
   → total menjadi 15 pegawai / Rp78.900.000.
2. Pilih `4`, hapus "Biro Administrasi Umum" (satu subtree)
   → total menjadi 13 pegawai / Rp70.800.000.
3. Pilih `5`, pindah "Lab Komputer B" ke "Prodi Teknik Informatika".
4. Pilih `6`, gabungkan "Lab Komputer B" ke "Lab Komputer A".
5. Pilih `7`, pecah "Prodi Teknik Informatika" menjadi
   "Unit Penelitian & Pengabdian TI" dengan anak
   "Mujahidin, S.Kom., M.Kom.; Ahmad Fauzan, M.Kom."
   (dipisah titik koma, karena nama dosen mengandung koma)
   → total tetap 13 pegawai / Rp70.800.000.
6. Pilih `9`, simpan ke `struktur_k3.txt`; pilih `11` untuk reset,
   lalu `10` untuk memuat kembali dan membuktikan totalnya sama.

Setelah setiap operasi yang berhasil, menu menampilkan total pegawai
dan total gaji terbaru, supaya efek operasinya langsung terlihat.

## Format berkas simpanan (teks berindentasi)

Satu simpul per baris, indentasi 2 spasi per tingkat kedalaman:

```
U|Nama Unit               untuk UnitOrganisasi
D|Nama Dosen|totalGaji    untuk Dosen
S|Nama Staf|totalGaji     untuk Staf
```

`totalGaji` ditulis sebagai angka bulat tanpa pemisah ribuan
(misalnya `8000000`). Urutan baris mengikuti urutan anak di pohon
(DFS), jadi urutan anak tetap sama setelah dimuat kembali.

Contoh 5 baris pertama `struktur_k3.txt`:

```
U|Universitas Muhammadiyah Sorong
  U|Fakultas Teknik
    U|Prodi Teknik Informatika
      D|Mujahidin, S.Kom., M.Kom.|8000000
      D|Nurul Fitriani, M.T.|6200000
```

Format yang salah saat memuat ditolak dengan pesan jelas + nomor
baris, misalnya: indentasi melompat, prefix bukan U/D/S, angka
tidak valid, Leaf tanpa induk, root bukan unit, atau ada dua root.

## Batasan persistensi (jujur, jangan disembunyikan saat presentasi)

Dosen/Staf di Bagian 1 **tidak punya getter** untuk jabatan/golongan
dan tidak memisahkan gaji pokok vs tunjangan di luar `totalGaji()`.
Karena itu berkas hanya bisa menyimpan **totalGaji** per pegawai.
Saat memuat, Dosen/Staf baru dibuat dengan:

- gajiPokok = totalGaji, tunjangan = 0
- jabatan fungsional (Dosen) / golongan (Staf) = "-"

**Total gaji dan jumlah pegawai tetap PERSIS sama** setelah
simpan-muat (data awal: Rp72.700.000 / 14 pegawai sebelum dan
sesudah). Yang hilang hanya rincian jabatan/golongan dan pemisah
gaji pokok vs tunjangan. Ini batasan dari API Bagian 1, bukan
kesalahan penyimpanan. Kalau dosen bertanya, jawab apa adanya
seperti di atas.

## Validasi input

- Nama kosong ditolak; nama tidak ditemukan: `Tidak ditemukan: '...'`.
- Induk/unit tujuan harus unit; kalau yang ditemukan adalah Leaf
  (Dosen/Staf), menu menolak dengan pesan yang jelas.
- Angka bukan angka atau negatif: pesan jelas, operasi dibatalkan.
- Root tidak boleh dihapus dan tidak dapat dipindah.
- Semua `IllegalArgumentException` dari Bagian 1 (misalnya tambah
  leluhur yang membentuk siklus, gabungkan diri sendiri, pecah
  dengan anak yang bukan anak langsung) ditampilkan sebagai
  `Gagal: <pesan>` — **tidak pernah ada stack trace** ke pengguna.
- Pilihan menu bukan angka atau di luar 0-11: `Pilihan tidak dikenal.`

## Daftar cek (sesuai lembar tugas Pertemuan 11)

- [x] 5 operasi penyesuaian struktur: tambah, hapus, pindah,
      gabungkan, pecah — semuanya ada di menu (2, 3, 4, 5, 6, 7)
- [x] 4 teknik aman dipakai lewat Bagian 1: satu induk, pencegahan
      siklus, cache + invalidasi berantai, DFS (`tampilkan`) & BFS (`cari`)
- [x] Simpan/muat berkas teks berindentasi (menu 9 dan 10)
- [x] Validasi input dengan pesan jelas, tanpa stack trace
- [x] Tanpa pemeriksaan tipe untuk operasi seragam: jenis simpul
      hanya dibedakan dengan `getClass()` sebagai penanda jenis
      untuk berkas/menu, sedangkan `totalGaji()`, `jumlahPegawai()`,
      dan `tampilkan()` tetap dipanggil secara seragam
- [x] UI konsol (bukan GUI Swing), sesuai keputusan kelompok
- [x] Data awal persis demo: 25 simpul, 11 unit + 14 pegawai,
      Rp72.700.000 / 14 pegawai
- [x] 15 uji JUnit Bagian 3 tidak diubah dan tetap di `test/`
