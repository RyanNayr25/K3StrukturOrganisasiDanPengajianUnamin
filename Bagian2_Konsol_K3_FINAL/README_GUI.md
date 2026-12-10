# Tampilan GUI (Swing + JTree) — Bagian 2 K3

`GuiK3.java` — tambahan atas permintaan dosen pengampu untuk video
presentasi (9 Des 2026). Menu konsol (`MenuKonsol.java`) tetap ada dan
tetap berfungsi; GUI ini bukan pengganti, melainkan tampilan kedua di
atas kelas Bagian 1 dan Bagian 2 yang sama persis.

## Cara compile & jalankan (Java 17+, di laptop)

```bat
javac -encoding UTF-8 -d out src/*.java
java -cp out GuiK3
```

Jendela menampilkan pohon sebagai **JTree** (diperbarui setiap kali
struktur berubah), total pegawai + total gaji di atas, dan tombol
untuk: Tambah Unit, Tambah Pegawai, Hapus, Pindah, Gabung, Pecah,
Cari (BFS), Simpan, Muat, Reset Data Awal, Keluar.

Semua operasi memanggil method Bagian 1 yang sama (`tambah()`,
`hapus()`, `pindahKe()`, `gabungkan()`, `pecah()`, `cari()`), dan
simpan/muat memakai `PenyimpananStruktur` yang sama. Validasi sama
dengan menu konsol: nama kosong ditolak, nama tidak ditemukan
dilaporkan, angka bukan angka / negatif ditolak, dan kesalahan
Bagian 1 (siklus, duplikat, dsb.) tampil sebagai dialog
"Gagal: ..." tanpa stack trace.

## Alur demo untuk video (maks. 5 menit)

| Waktu | Yang ditampilkan |
| --- | --- |
| 0:00–0:40 | Perkenalan + alasan memilih judul K3: struktur organisasi & penggajian UNAMIN adalah hierarki nyata di kampus sendiri, dan total gaji murni penjumlahan sehingga paling mudah diuji |
| 0:40–1:20 | Jobdesk: Ryan Taufik Hidayat — Bagian 1 (arsitek & struktur inti); Mokhammad Misbakhul Munir — Bagian 2 (menu konsol, GUI, persistensi) + Bagian 3 (15 uji JUnit, laporan, slide) |
| 1:20–3:40 | Jalankan GUI: tampilkan pohon (25 simpul, 14 pegawai, Rp72.700.000) → Tambah Pegawai → Hapus "Biro Administrasi Umum" (13 pegawai, Rp70.800.000) → Pindah "Lab Komputer B" → Gabung → Pecah → Cari "Dewi Anggraini" → Simpan & Muat berkas |
| 3:40–4:40 | Hasil: total akhir 13 pegawai Rp70.800.000, bukti cache (rekalkulasi 19 → 19), 15 uji JUnit (11 dasar + 4 pembuktian perbaikan) |
| 4:40–5:00 | Penutup + ucapan terima kasih |

Catatan: video direkam sendiri oleh Munir; file ini hanya bahan
tampilan dan panduan alurnya.
