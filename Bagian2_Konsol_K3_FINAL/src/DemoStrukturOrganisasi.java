import java.util.List;

/**
 * Client/Demo — Studi Kasus K3: Struktur Organisasi & Penggajian UNAMIN.
 * Universitas -> Fakultas -> Prodi/Lab/Unit -> Pegawai (Dosen/Staf).
 *
 * PENTING: kelas ini TIDAK PERNAH memakai instanceof untuk operasi seragam.
 * Semua pemanggilan (tambah, hapus, pindahKe, gabungkan, pecah, cari,
 * tampilkan, totalGaji, jumlahPegawai) murni lewat referensi Component/
 * Composite — sesuai "Lima Kesalahan Umum" butir 5.
 */
public class DemoStrukturOrganisasi {

    public static void main(String[] args) {
        System.out.println("=== STRUKTUR ORGANISASI & PENGGAJIAN UNAMIN (COMPOSITE PATTERN) ===\n");

        // ---------- Bangun struktur awal ----------
        UnitOrganisasi universitas = new UnitOrganisasi("Universitas Muhammadiyah Sorong");

        UnitOrganisasi fakTeknik = new UnitOrganisasi("Fakultas Teknik");
        UnitOrganisasi prodiTI = new UnitOrganisasi("Prodi Teknik Informatika");
        prodiTI.tambah(new Dosen("Mujahidin, S.Kom., M.Kom.", "Lektor", 6_500_000, 1_500_000));
        prodiTI.tambah(new Dosen("Nurul Fitriani, M.T.", "Asisten Ahli", 5_200_000, 1_000_000));
        prodiTI.tambah(new Dosen("Ahmad Fauzan, M.Kom.", "Lektor Kepala", 7_800_000, 2_000_000));
        prodiTI.tambah(new Staf("Siti Marlina", "III/a", 3_200_000, 800_000));

        UnitOrganisasi prodiSipil = new UnitOrganisasi("Prodi Teknik Sipil");
        prodiSipil.tambah(new Dosen("Yusuf Pratama, M.T.", "Asisten Ahli", 5_200_000, 1_000_000));
        prodiSipil.tambah(new Staf("Dewi Anggraini", "II/c", 2_800_000, 600_000));

        UnitOrganisasi labKomputerA = new UnitOrganisasi("Lab Komputer A");
        labKomputerA.tambah(new Staf("Rizky Ramadhan", "II/b", 2_600_000, 500_000));

        UnitOrganisasi labKomputerB = new UnitOrganisasi("Lab Komputer B");
        labKomputerB.tambah(new Staf("Putri Lestari", "II/b", 2_600_000, 500_000));

        fakTeknik.tambah(prodiTI);
        fakTeknik.tambah(prodiSipil);
        fakTeknik.tambah(labKomputerA);
        fakTeknik.tambah(labKomputerB);

        UnitOrganisasi fakEkonomi = new UnitOrganisasi("Fakultas Ekonomi dan Bisnis Islam");
        UnitOrganisasi prodiManajemen = new UnitOrganisasi("Prodi Manajemen");
        prodiManajemen.tambah(new Dosen("Hendra Gunawan, M.M.", "Asisten Ahli", 5_000_000, 900_000));
        prodiManajemen.tambah(new Staf("Fitriani Hamid", "III/a", 3_200_000, 800_000));
        fakEkonomi.tambah(prodiManajemen);

        UnitOrganisasi fakAgama = new UnitOrganisasi("Fakultas Agama Islam");
        UnitOrganisasi prodiPAI = new UnitOrganisasi("Prodi Pendidikan Agama Islam");
        prodiPAI.tambah(new Dosen("Ust. Abdul Karim, M.Pd.I", "Lektor", 6_000_000, 1_500_000));
        prodiPAI.tambah(new Staf("Maryam Salsabila", "II/c", 2_800_000, 600_000));
        fakAgama.tambah(prodiPAI);

        UnitOrganisasi biro = new UnitOrganisasi("Biro Administrasi Umum");
        biro.tambah(new Staf("Bambang Suryadi", "III/b", 3_500_000, 900_000));
        biro.tambah(new Staf("Indah Permatasari", "II/d", 3_000_000, 700_000));

        universitas.tambah(fakTeknik);
        universitas.tambah(fakEkonomi);
        universitas.tambah(fakAgama);
        universitas.tambah(biro);

        System.out.println("----- STRUKTUR SEBELUM PENYESUAIAN -----");
        universitas.tampilkan("");
        System.out.println("\nTotal pegawai   : " + universitas.jumlahPegawai());
        System.out.println("Total gaji      : " + formatRupiah(universitas.totalGaji()));
        System.out.println("Rekalkulasi sejauh ini (cache miss): " + UnitOrganisasi.getHitungRekalkulasi());

        // ---------- (a) Penambahan: Leaf baru ----------
        System.out.println("\n>>> (a) PENAMBAHAN: merekrut dosen baru di Prodi Teknik Informatika ...");
        prodiTI.tambah(new Dosen("Yusri Amin, M.Kom.", "Asisten Ahli", 5_200_000, 1_000_000));

        // ---------- (b) Penghapusan: satu subtree sekaligus ----------
        System.out.println(">>> (b) PENGHAPUSAN: Biro Administrasi Umum dibubarkan (dihapus sebagai satu subtree) ...");
        universitas.hapus(biro);

        // ---------- (c) Pemindahan: Composite ke induk lain ----------
        System.out.println(">>> (c) PEMINDAHAN: 'Lab Komputer B' dipindah menjadi sub-unit dari 'Prodi Teknik Informatika' ...");
        labKomputerB.pindahKe(prodiTI);

        System.out.println("\n----- STRUKTUR SESUDAH (a)-(c) -----");
        universitas.tampilkan("");
        System.out.println("\nTotal pegawai   : " + universitas.jumlahPegawai());
        System.out.println("Total gaji      : " + formatRupiah(universitas.totalGaji()));

        // ---------- (d) Percobaan pemindahan yang membentuk siklus ----------
        System.out.println("\n>>> (d) PERCOBAAN SIKLUS: memindahkan 'Fakultas Teknik' ke dalam anaknya sendiri "
            + "'Prodi Teknik Informatika' ...");
        try {
            fakTeknik.pindahKe(prodiTI);
            System.out.println("    (!) SEHARUSNYA TIDAK SAMPAI DI SINI -- pencegahan siklus gagal.");
        } catch (IllegalArgumentException e) {
            System.out.println("    DITOLAK sesuai rancangan -> " + e.getMessage());
        }

        // ---------- Penggabungan ----------
        System.out.println("\n>>> PENGGABUNGAN: 'Lab Komputer B' (kini di bawah Prodi TI) digabungkan ke 'Lab Komputer A' ...");
        labKomputerA.gabungkan(labKomputerB);
        System.out.println("    Induk 'Lab Komputer B' sekarang: "
            + (labKomputerB.getInduk() == null ? "null (sudah dilepas dari pohon)" : labKomputerB.getInduk().getNama()));

        // ---------- Pemecahan ----------
        System.out.println("\n>>> PEMECAHAN: 'Prodi Teknik Informatika' dipecah -- dua dosen senior ditempatkan "
            + "pada unit baru 'Unit Penelitian & Pengabdian TI' ...");
        Dosen dosenMujahidin = (Dosen) prodiTI.cari("Mujahidin, S.Kom., M.Kom.");
        Dosen dosenFauzan = (Dosen) prodiTI.cari("Ahmad Fauzan, M.Kom.");
        UnitOrganisasi unitPenelitian = prodiTI.pecah(
            "Unit Penelitian & Pengabdian TI",
            List.of(dosenMujahidin, dosenFauzan)
        );

        System.out.println("\n----- STRUKTUR AKHIR (setelah gabung & pecah) -----");
        universitas.tampilkan("");

        // ---------- (e) Bukti cache diperbarui dengan benar ----------
        System.out.println("\n>>> (e) BUKTI CACHE + INVALIDASI BERANTAI:");
        int rekalkulasiSebelum = UnitOrganisasi.getHitungRekalkulasi();
        double totalAkhir1 = universitas.totalGaji();
        int rekalkulasiSesudahPanggilan1 = UnitOrganisasi.getHitungRekalkulasi();
        double totalAkhir2 = universitas.totalGaji(); // panggilan kedua -> harus pakai cache, TIDAK rekalkulasi
        int rekalkulasiSesudahPanggilan2 = UnitOrganisasi.getHitungRekalkulasi();

        System.out.println("    Total gaji Universitas (panggilan ke-1) : " + formatRupiah(totalAkhir1)
            + "  [rekalkulasi: " + rekalkulasiSesudahPanggilan1 + "]");
        System.out.println("    Total gaji Universitas (panggilan ke-2) : " + formatRupiah(totalAkhir2)
            + "  [rekalkulasi: " + rekalkulasiSesudahPanggilan2 + "]");
        System.out.println("    -> Nilai sama (" + (totalAkhir1 == totalAkhir2)
            + ") dan jumlah rekalkulasi TIDAK bertambah pada panggilan ke-2 ("
            + rekalkulasiSesudahPanggilan1 + " -> " + rekalkulasiSesudahPanggilan2
            + "), membuktikan cache dipakai, bukan dihitung ulang.");

        // Verifikasi manual: jumlahkan ulang dari Prodi TI secara independen untuk cross-check.
        double totalProdiTIManual = 0;
        for (var k : prodiTI.getAnak()) totalProdiTIManual += k.totalGaji();
        System.out.println("    Cross-check manual total 'Prodi Teknik Informatika': "
            + formatRupiah(totalProdiTIManual) + " (sesuai cache: "
            + formatRupiah(prodiTI.totalGaji()) + ")");

        // ---------- Penelusuran BFS ----------
        System.out.println("\n=== PENCARIAN UNIT/PEGAWAI MENGGUNAKAN BFS ===");
        String[] dicariSemua = {
            "Unit Penelitian & Pengabdian TI", "Lab Komputer A", "Dewi Anggraini", "Biro Administrasi Umum"
        };
        for (String namaDicari : dicariSemua) {
            KomponenOrganisasi hasil = universitas.cari(namaDicari);
            if (hasil != null) {
                System.out.println("    Cari '" + namaDicari + "': DITEMUKAN (" + hasil.getClass().getSimpleName() + ")");
            } else {
                System.out.println("    Cari '" + namaDicari + "': TIDAK DITEMUKAN di struktur saat ini");
            }
        }

        System.out.println("\nTotal pegawai akhir seluruh universitas : " + universitas.jumlahPegawai());
        System.out.println("Total gaji akhir seluruh universitas    : " + formatRupiah(universitas.totalGaji()));
    }

    private static String formatRupiah(double angka) {
        return String.format("Rp%,.0f", angka);
    }
}
