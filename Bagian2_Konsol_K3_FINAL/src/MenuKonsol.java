import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * MenuKonsol — Bagian 2 (Antarmuka &amp; Data), studi kasus K3.
 *
 * Menu konsol interaktif untuk struktur organisasi &amp; penggajian UNAMIN.
 * Memanggil kelima operasi penyesuaian struktur dari Bagian 1
 * (tambah, hapus, pindahKe, gabungkan, pecah), pencarian BFS (cari),
 * penelusuran DFS (tampilkan), serta simpan/muat berkas teks
 * (PenyimpananStruktur) dan reset ke data awal (DataAwal).
 *
 * ATURAN VALIDASI (sesuai lembar tugas Pertemuan 11):
 * - Semua input divalidasi di sini, sebelum memanggil Bagian 1.
 * - Nama kosong ditolak; nama tidak ditemukan: "Tidak ditemukan: ...".
 * - Angka bukan angka / negatif: pesan jelas, operasi dibatalkan.
 * - Semua IllegalArgumentException dari Bagian 1 ditangkap dan
 *   ditampilkan sebagai "Gagal: &lt;pesan&gt;".
 * - TIDAK PERNAH ada stack trace ke pengguna.
 * - Pilihan menu bukan angka atau di luar 0-11: "Pilihan tidak dikenal."
 *
 * Catatan tentang pengecekan jenis simpul:
 * Induk/unit tujuan dicek dengan {@code getClass() == UnitOrganisasi.class},
 * BUKAN dengan operator pemeriksaan tipe. Itu hanya pengecekan "apakah simpul ini
 * boleh jadi induk" sebelum memanggil tambah()/gabungkan()/pecah();
 * operasi seragam (totalGaji(), jumlahPegawai(), tampilkan()) tetap
 * dipanggil lewat referensi KomponenOrganisasi tanpa membedakan jenis.
 */
public class MenuKonsol {

    public static void main(String[] args) {
        UnitOrganisasi root = DataAwal.bangunStrukturAwal();
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== MENU KONSOL - STRUKTUR ORGANISASI & PENGGAJIAN UNAMIN (K3) ===");
        System.out.println("Data awal dimuat: 25 simpul (11 unit + 14 pegawai).");
        tampilkanTotal(root);

        boolean jalan = true;
        while (jalan) {
            cetakMenu();
            System.out.print("Pilih menu (0-11): ");
            String barisPilihan;
            try {
                if (!scanner.hasNextLine()) {
                    break;
                }
                barisPilihan = scanner.nextLine().trim();
            } catch (NoSuchElementException e) {
                break;
            }
            int pilihan;
            try {
                pilihan = Integer.parseInt(barisPilihan);
            } catch (NumberFormatException e) {
                System.out.println("Pilihan tidak dikenal.");
                continue;
            }
            switch (pilihan) {
                case 0:
                    System.out.println("Keluar. Sampai jumpa.");
                    jalan = false;
                    break;
                case 1:
                    root.tampilkan("");
                    tampilkanTotal(root);
                    break;
                case 2:
                    root = tambahUnit(scanner, root);
                    break;
                case 3:
                    root = tambahPegawai(scanner, root);
                    break;
                case 4:
                    root = hapusSimpul(scanner, root);
                    break;
                case 5:
                    root = pindahSimpul(scanner, root);
                    break;
                case 6:
                    root = gabungkanUnit(scanner, root);
                    break;
                case 7:
                    root = pecahUnit(scanner, root);
                    break;
                case 8:
                    cariSimpul(scanner, root);
                    break;
                case 9:
                    simpanKeBerkas(scanner, root);
                    break;
                case 10:
                    root = muatDariBerkas(scanner, root);
                    break;
                case 11:
                    root = DataAwal.bangunStrukturAwal();
                    System.out.println("Data awal dimuat ulang (25 simpul, 11 unit + 14 pegawai).");
                    tampilkanTotal(root);
                    break;
                default:
                    System.out.println("Pilihan tidak dikenal.");
                    break;
            }
        }
        scanner.close();
    }

    private static void cetakMenu() {
        System.out.println();
        System.out.println("----- MENU -----");
        System.out.println(" 0  Keluar");
        System.out.println(" 1  Tampilkan struktur (DFS + total pegawai & total gaji)");
        System.out.println(" 2  Tambah unit baru");
        System.out.println(" 3  Tambah pegawai baru (Dosen/Staf)");
        System.out.println(" 4  Hapus simpul (berdasarkan nama, root tidak boleh dihapus)");
        System.out.println(" 5  Pindah simpul (ke induk baru)");
        System.out.println(" 6  Gabungkan unit (unit sumber ke unit tujuan)");
        System.out.println(" 7  Pecah unit (sebagian anak ke unit baru)");
        System.out.println(" 8  Cari simpul (BFS)");
        System.out.println(" 9  Simpan ke berkas");
        System.out.println("10  Muat dari berkas");
        System.out.println("11  Muat ulang data awal (reset ke 25 simpul demo)");
    }

    // ---------------- Pembantu input ----------------

    /** Membaca satu baris, dipangkas spasi di ujung. */
    private static String tanya(Scanner scanner, String pertanyaan) {
        System.out.print(pertanyaan);
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }

    /**
     * Membaca angka. Mengembalikan null (dan sudah mencetak pesan) kalau
     * input bukan angka atau negatif — pemanggil membatalkan operasinya.
     */
    private static Double bacaAngka(Scanner scanner, String pertanyaan) {
        String teks = tanya(scanner, pertanyaan);
        double nilai;
        try {
            nilai = Double.parseDouble(teks);
        } catch (NumberFormatException e) {
            System.out.println("Gagal: '" + teks + "' bukan angka. Masukkan angka, misalnya 5000000.");
            return null;
        }
        if (nilai < 0) {
            System.out.println("Gagal: angka tidak boleh negatif.");
            return null;
        }
        return nilai;
    }

    /** Mencari simpul berdasarkan nama (BFS); null kalau tidak ditemukan (pesan sudah dicetak). */
    private static KomponenOrganisasi cariSimpulAtauPesan(UnitOrganisasi root, String nama) {
        if (nama == null || nama.isEmpty()) {
            System.out.println("Gagal: nama tidak boleh kosong.");
            return null;
        }
        KomponenOrganisasi hasil = root.cari(nama);
        if (hasil == null) {
            System.out.println("Tidak ditemukan: '" + nama + "'.");
            return null;
        }
        return hasil;
    }

    /**
     * Mencari unit berdasarkan nama; null kalau tidak ditemukan atau yang
     * ditemukan adalah Leaf (pesan sudah dicetak).
     */
    private static UnitOrganisasi cariUnitAtauPesan(UnitOrganisasi root, String nama) {
        KomponenOrganisasi hasil = cariSimpulAtauPesan(root, nama);
        if (hasil == null) {
            return null;
        }
        if (hasil.getClass() != UnitOrganisasi.class) {
            System.out.println("Gagal: '" + nama + "' adalah "
                    + hasil.getClass().getSimpleName()
                    + ", bukan unit. Induk harus unit.");
            return null;
        }
        return (UnitOrganisasi) hasil; // aman: sudah dicek getClass() di atas
    }

    private static String formatRupiah(double angka) {
        return String.format("Rp%,.0f", angka);
    }

    private static void tampilkanTotal(UnitOrganisasi root) {
        System.out.println("Total sekarang: " + root.jumlahPegawai()
                + " pegawai, " + formatRupiah(root.totalGaji()) + ".");
    }

    // ---------------- Operasi menu ----------------

    private static UnitOrganisasi tambahUnit(Scanner scanner, UnitOrganisasi root) {
        String namaBaru = tanya(scanner, "Nama unit baru: ");
        if (namaBaru.isEmpty()) {
            System.out.println("Gagal: nama unit baru tidak boleh kosong.");
            return root;
        }
        UnitOrganisasi induk = cariUnitAtauPesan(root, tanya(scanner, "Nama induk (unit): "));
        if (induk == null) {
            return root;
        }
        try {
            induk.tambah(new UnitOrganisasi(namaBaru));
            System.out.println("Unit '" + namaBaru + "' ditambahkan di bawah '" + induk.getNama() + "'.");
            tampilkanTotal(root);
        } catch (IllegalArgumentException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
        return root;
    }

    private static UnitOrganisasi tambahPegawai(Scanner scanner, UnitOrganisasi root) {
        String jenis = tanya(scanner, "Jenis pegawai (1 = Dosen, 2 = Staf): ");
        int pilihanJenis;
        try {
            pilihanJenis = Integer.parseInt(jenis);
        } catch (NumberFormatException e) {
            System.out.println("Pilihan tidak dikenal.");
            return root;
        }
        if (pilihanJenis != 1 && pilihanJenis != 2) {
            System.out.println("Pilihan tidak dikenal.");
            return root;
        }
        String nama = tanya(scanner, "Nama pegawai: ");
        if (nama.isEmpty()) {
            System.out.println("Gagal: nama pegawai tidak boleh kosong.");
            return root;
        }
        String jabatanAtauGolongan = tanya(scanner,
                pilihanJenis == 1 ? "Jabatan fungsional (misalnya Lektor): "
                        : "Golongan (misalnya III/a): ");
        if (jabatanAtauGolongan.isEmpty()) {
            System.out.println("Gagal: jabatan/golongan tidak boleh kosong.");
            return root;
        }
        Double gajiPokok = bacaAngka(scanner, "Gaji pokok (angka, misalnya 6500000): ");
        if (gajiPokok == null) {
            return root;
        }
        Double tunjangan = bacaAngka(scanner, "Tunjangan (angka, misalnya 1500000): ");
        if (tunjangan == null) {
            return root;
        }
        UnitOrganisasi induk = cariUnitAtauPesan(root, tanya(scanner, "Nama induk (unit): "));
        if (induk == null) {
            return root;
        }
        try {
            KomponenOrganisasi pegawai;
            if (pilihanJenis == 1) {
                pegawai = new Dosen(nama, jabatanAtauGolongan, gajiPokok, tunjangan);
            } else {
                pegawai = new Staf(nama, jabatanAtauGolongan, gajiPokok, tunjangan);
            }
            induk.tambah(pegawai);
            System.out.println("Pegawai '" + nama + "' ditambahkan di bawah '" + induk.getNama() + "'.");
            tampilkanTotal(root);
        } catch (IllegalArgumentException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
        return root;
    }

    private static UnitOrganisasi hapusSimpul(Scanner scanner, UnitOrganisasi root) {
        KomponenOrganisasi simpul = cariSimpulAtauPesan(root, tanya(scanner, "Nama simpul yang dihapus: "));
        if (simpul == null) {
            return root;
        }
        if (simpul.getInduk() == null) {
            System.out.println("Gagal: root '" + simpul.getNama() + "' tidak boleh dihapus.");
            return root;
        }
        UnitOrganisasi induk = simpul.getInduk();
        induk.hapus(simpul);
        System.out.println("Simpul '" + simpul.getNama() + "' dihapus dari '" + induk.getNama() + "'.");
        tampilkanTotal(root);
        return root;
    }

    private static UnitOrganisasi pindahSimpul(Scanner scanner, UnitOrganisasi root) {
        KomponenOrganisasi simpul = cariSimpulAtauPesan(root, tanya(scanner, "Nama simpul yang dipindah: "));
        if (simpul == null) {
            return root;
        }
        if (simpul == root) {
            System.out.println("Gagal: root '" + simpul.getNama() + "' tidak dapat dipindah.");
            return root;
        }
        UnitOrganisasi indukBaru = cariUnitAtauPesan(root, tanya(scanner, "Nama induk baru (unit): "));
        if (indukBaru == null) {
            return root;
        }
        try {
            simpul.pindahKe(indukBaru);
            System.out.println("Simpul '" + simpul.getNama() + "' dipindah ke '" + indukBaru.getNama() + "'.");
            tampilkanTotal(root);
        } catch (IllegalArgumentException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
        return root;
    }

    private static UnitOrganisasi gabungkanUnit(Scanner scanner, UnitOrganisasi root) {
        UnitOrganisasi sumber = cariUnitAtauPesan(root, tanya(scanner, "Nama unit sumber (yang digabungkan): "));
        if (sumber == null) {
            return root;
        }
        UnitOrganisasi tujuan = cariUnitAtauPesan(root, tanya(scanner, "Nama unit tujuan: "));
        if (tujuan == null) {
            return root;
        }
        try {
            tujuan.gabungkan(sumber);
            System.out.println("Unit '" + sumber.getNama() + "' digabungkan ke '" + tujuan.getNama() + "'.");
            tampilkanTotal(root);
        } catch (IllegalArgumentException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
        return root;
    }

    private static UnitOrganisasi pecahUnit(Scanner scanner, UnitOrganisasi root) {
        UnitOrganisasi unit = cariUnitAtauPesan(root, tanya(scanner, "Nama unit yang dipecah: "));
        if (unit == null) {
            return root;
        }
        String namaBaru = tanya(scanner, "Nama unit baru: ");
        if (namaBaru.isEmpty()) {
            System.out.println("Gagal: nama unit baru tidak boleh kosong.");
            return root;
        }
        String daftarTeks = tanya(scanner, "Nama anak yang dipindah, dipisah titik koma (;): ");
        if (daftarTeks.isEmpty()) {
            System.out.println("Gagal: daftar anak tidak boleh kosong.");
            return root;
        }
        List<KomponenOrganisasi> daftar = new ArrayList<>();
        // Pemisah titik koma, BUKAN koma: nama dosen mengandung koma
        // (misalnya "Mujahidin, S.Kom., M.Kom."), jadi koma akan memotong nama.
        for (String namaAnak : daftarTeks.split(";")) {
            String nama = namaAnak.trim();
            if (nama.isEmpty()) {
                continue;
            }
            KomponenOrganisasi anak = root.cari(nama);
            if (anak == null) {
                System.out.println("Tidak ditemukan: '" + nama + "'.");
                return root;
            }
            if (anak.getInduk() != unit) {
                System.out.println("Gagal: '" + nama + "' bukan anak langsung dari '"
                        + unit.getNama() + "'.");
                return root;
            }
            daftar.add(anak);
        }
        if (daftar.isEmpty()) {
            System.out.println("Gagal: daftar anak tidak boleh kosong.");
            return root;
        }
        try {
            UnitOrganisasi unitBaru = unit.pecah(namaBaru, daftar);
            System.out.println("Unit '" + unit.getNama() + "' dipecah; unit baru '"
                    + unitBaru.getNama() + "' berisi " + unitBaru.jumlahPegawai() + " pegawai.");
            tampilkanTotal(root);
        } catch (IllegalArgumentException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
        return root;
    }

    private static void cariSimpul(Scanner scanner, UnitOrganisasi root) {
        KomponenOrganisasi hasil = cariSimpulAtauPesan(root, tanya(scanner, "Nama simpul yang dicari: "));
        if (hasil == null) {
            return;
        }
        String induk = hasil.getInduk() == null ? "(root, tidak punya induk)" : hasil.getInduk().getNama();
        System.out.println("Ditemukan: '" + hasil.getNama() + "'");
        System.out.println("  Jenis       : " + hasil.getClass().getSimpleName());
        System.out.println("  Induk       : " + induk);
        System.out.println("  Total gaji  : " + formatRupiah(hasil.totalGaji()));
        System.out.println("  Jumlah pegawai : " + hasil.jumlahPegawai());
    }

    private static void simpanKeBerkas(Scanner scanner, UnitOrganisasi root) {
        String namaBerkas = tanya(scanner, "Nama berkas [struktur_k3.txt]: ");
        if (namaBerkas.isEmpty()) {
            namaBerkas = "struktur_k3.txt";
        }
        try {
            PenyimpananStruktur.simpan(root, namaBerkas);
            System.out.println("Struktur disimpan ke '" + namaBerkas + "'.");
        } catch (IOException e) {
            System.out.println("Gagal menyimpan: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }

    private static UnitOrganisasi muatDariBerkas(Scanner scanner, UnitOrganisasi root) {
        String namaBerkas = tanya(scanner, "Nama berkas [struktur_k3.txt]: ");
        if (namaBerkas.isEmpty()) {
            namaBerkas = "struktur_k3.txt";
        }
        try {
            UnitOrganisasi hasil = PenyimpananStruktur.muat(namaBerkas);
            System.out.println("Struktur dimuat dari '" + namaBerkas + "'.");
            tampilkanTotal(hasil);
            return hasil;
        } catch (IOException e) {
            System.out.println("Gagal memuat: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
        return root;
    }
}
