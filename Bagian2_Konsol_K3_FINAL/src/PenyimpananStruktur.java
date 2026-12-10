import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * PenyimpananStruktur — Bagian 2 (Antarmuka &amp; Data), studi kasus K3.
 *
 * Simpan/muat struktur organisasi ke berkas TEKS BERINDENTASI
 * (bukan JSON, supaya tidak butuh library eksternal).
 *
 * Format — satu simpul per baris, indentasi 2 spasi per tingkat:
 *   U|Nama Unit                  untuk UnitOrganisasi
 *   D|Nama Dosen|totalGaji       untuk Dosen
 *   S|Nama Staf|totalGaji        untuk Staf
 * totalGaji ditulis sebagai angka bulat tanpa pemisah ribuan
 * (misalnya 8000000). Urutan baris mengikuti urutan anak di pohon
 * (getAnak(), traversal DFS), jadi struktur yang dimuat kembali
 * mempunyai urutan anak yang sama.
 *
 * ------------------------------------------------------------------
 * BATASAN JUJUR (wajib dibaca sebelum presentasi):
 * Dosen/Staf di Bagian 1 TIDAK punya getter untuk jabatan/golongan
 * dan TIDAK memisahkan gaji pokok vs tunjangan di luar totalGaji().
 * Karena itu berkas ini hanya bisa menyimpan totalGaji per pegawai.
 * Saat muat, Dosen/Staf baru dibuat dengan:
 *   gajiPokok = totalGaji, tunjangan = 0,
 *   jabatan fungsional (Dosen) / golongan (Staf) = "-".
 * Total gaji dan jumlah pegawai tetap PERSIS sama setelah simpan-muat;
 * yang hilang hanya rincian jabatan/golongan dan pemisah gaji pokok
 * vs tunjangan. Ini batasan dari API Bagian 1, bukan kesalahan
 * penyimpanan, dan sudah ditulis di README_Bagian2.md.
 * ------------------------------------------------------------------
 *
 * Catatan tentang pengecekan jenis simpul:
 * Di bawah ini jenis simpul dibedakan dengan
 * {@code getClass() == UnitOrganisasi.class} / {@code getClass().getSimpleName()},
 * BUKAN dengan operator pemeriksaan tipe. Itu hanya penanda jenis (tag) untuk
 * menulis/membaca berkas — operasi seragam (totalGaji(),
 * jumlahPegawai(), tampilkan()) tetap dipanggil lewat referensi
 * KomponenOrganisasi tanpa membedakan jenisnya, sesuai aturan
 * "Lima Kesalahan Umum" butir 5.
 */
public class PenyimpananStruktur {

    /** Menulis pohon (root = Universitas) ke berkas teks. */
    public static void simpan(UnitOrganisasi root, String namaBerkas) throws IOException {
        if (root == null) {
            throw new IllegalArgumentException("Tidak dapat menyimpan struktur null.");
        }
        if (namaBerkas == null || namaBerkas.isBlank()) {
            throw new IllegalArgumentException("Nama berkas tidak boleh kosong.");
        }
        Path berkas = Path.of(namaBerkas);
        try (BufferedWriter tulis = Files.newBufferedWriter(berkas, StandardCharsets.UTF_8)) {
            tulisSimpul(tulis, root, 0);
        }
    }

    /** Menulis satu simpul beserta seluruh anaknya (DFS, hanya baca). */
    private static void tulisSimpul(BufferedWriter tulis, KomponenOrganisasi simpul, int kedalaman)
            throws IOException {
        String indent = "  ".repeat(kedalaman);
        // Penanda jenis untuk berkas saja; totalGaji() tetap operasi seragam.
        if (simpul.getClass() == UnitOrganisasi.class) {
            tulis.write(indent + "U|" + simpul.getNama());
        } else if (simpul.getClass() == Dosen.class) {
            tulis.write(indent + "D|" + simpul.getNama() + "|" + bulatkan(simpul.totalGaji()));
        } else if (simpul.getClass() == Staf.class) {
            tulis.write(indent + "S|" + simpul.getNama() + "|" + bulatkan(simpul.totalGaji()));
        } else {
            throw new IllegalArgumentException(
                    "Jenis simpul tidak dikenal: " + simpul.getClass().getSimpleName());
        }
        tulis.newLine();
        // getAnak() hanya dibaca (read-only), tidak pernah dimutasi.
        for (KomponenOrganisasi anak : simpul.getAnak()) {
            tulisSimpul(tulis, anak, kedalaman + 1);
        }
    }

    /** totalGaji() mengembalikan double; semua gaji di K3 adalah bilangan bulat. */
    private static long bulatkan(double totalGaji) {
        return Math.round(totalGaji);
    }

    /**
     * Membaca berkas teks dan membangun kembali pohonnya.
     * Mengembalikan root (UnitOrganisasi). Format yang salah dilempar
     * sebagai IllegalArgumentException dengan pesan jelas + nomor baris.
     */
    public static UnitOrganisasi muat(String namaBerkas) throws IOException {
        if (namaBerkas == null || namaBerkas.isBlank()) {
            throw new IllegalArgumentException("Nama berkas tidak boleh kosong.");
        }
        Path berkas = Path.of(namaBerkas);
        List<String> baris = Files.readAllLines(berkas, StandardCharsets.UTF_8);

        UnitOrganisasi root = null;
        // tumpukan: indeks = kedalaman, isi = unit pada kedalaman itu.
        List<UnitOrganisasi> tumpukan = new ArrayList<>();
        int kedalamanSebelumnya = -1;
        int nomorBaris = 0;

        for (String barisMentah : baris) {
            nomorBaris++;
            if (barisMentah.isBlank()) {
                continue; // baris kosong diabaikan (misalnya baris akhir)
            }
            if (barisMentah.startsWith("\t") || barisMentah.contains("\t")) {
                throw new IllegalArgumentException(
                        "Baris " + nomorBaris + ": indentasi harus spasi, bukan tab.");
            }
            int spasi = 0;
            while (spasi < barisMentah.length() && barisMentah.charAt(spasi) == ' ') {
                spasi++;
            }
            if (spasi % 2 != 0) {
                throw new IllegalArgumentException(
                        "Baris " + nomorBaris + ": indentasi harus kelipatan 2 spasi.");
            }
            int kedalaman = spasi / 2;
            if (kedalaman > kedalamanSebelumnya + 1) {
                throw new IllegalArgumentException(
                        "Baris " + nomorBaris + ": indentasi melompat dari kedalaman "
                        + kedalamanSebelumnya + " ke " + kedalaman
                        + " (maksimal naik 1 tingkat).");
            }
            String isi = barisMentah.substring(spasi);
            String[] bagian = isi.split("\\|", -1);

            String jenis = bagian[0];
            if (!jenis.equals("U") && !jenis.equals("D") && !jenis.equals("S")) {
                throw new IllegalArgumentException(
                        "Baris " + nomorBaris + ": prefix tidak dikenal '" + jenis
                        + "' (harus U, D, atau S).");
            }
            if (jenis.equals("U") && bagian.length != 2) {
                throw new IllegalArgumentException(
                        "Baris " + nomorBaris + ": baris unit harus berisi 'U|Nama Unit'.");
            }
            if (!jenis.equals("U") && bagian.length != 3) {
                throw new IllegalArgumentException(
                        "Baris " + nomorBaris + ": baris pegawai harus berisi "
                        + "'D|Nama|totalGaji' atau 'S|Nama|totalGaji'.");
            }
            String nama = bagian[1].trim();
            if (nama.isEmpty()) {
                throw new IllegalArgumentException(
                        "Baris " + nomorBaris + ": nama tidak boleh kosong.");
            }
            if (nama.contains("|")) {
                throw new IllegalArgumentException(
                        "Baris " + nomorBaris + ": nama tidak boleh mengandung karakter '|'.");
            }

            // Sesuaikan tumpukan dengan kedalaman baris ini.
            while (tumpukan.size() > kedalaman) {
                tumpukan.remove(tumpukan.size() - 1);
            }
            if (kedalaman > tumpukan.size()) {
                throw new IllegalArgumentException(
                        "Baris " + nomorBaris + ": tidak ada induk pada kedalaman "
                        + (kedalaman - 1) + " (indentasi melompat).");
            }

            if (kedalaman == 0) {
                if (root != null) {
                    throw new IllegalArgumentException(
                            "Baris " + nomorBaris + ": hanya boleh ada satu root (kedalaman 0).");
                }
                if (!jenis.equals("U")) {
                    throw new IllegalArgumentException(
                            "Baris " + nomorBaris + ": baris pertama (root) harus unit (U), "
                            + "bukan pegawai.");
                }
                root = new UnitOrganisasi(nama);
                tumpukan.add(root);
            } else {
                UnitOrganisasi induk = tumpukan.get(kedalaman - 1);
                if (jenis.equals("U")) {
                    UnitOrganisasi unit = new UnitOrganisasi(nama);
                    induk.tambah(unit);
                    tumpukan.add(unit);
                } else {
                    long totalGaji = bacaTotalGaji(bagian[2], nomorBaris);
                    // Lihat batasan di komentar class: jabatan/golongan "-",
                    // gaji pokok = total, tunjangan = 0.
                    KomponenOrganisasi pegawai;
                    if (jenis.equals("D")) {
                        pegawai = new Dosen(nama, "-", totalGaji, 0);
                    } else {
                        pegawai = new Staf(nama, "-", totalGaji, 0);
                    }
                    induk.tambah(pegawai);
                }
            }
            kedalamanSebelumnya = kedalaman;
        }

        if (root == null) {
            throw new IllegalArgumentException("Berkas kosong: tidak ada struktur yang dimuat.");
        }
        return root;
    }

    /** Membaca totalGaji; angka bukan angka atau negatif ditolak dengan nomor baris. */
    private static long bacaTotalGaji(String teks, int nomorBaris) {
        long nilai;
        try {
            nilai = Long.parseLong(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Baris " + nomorBaris + ": total gaji '" + teks + "' bukan angka yang valid.");
        }
        if (nilai < 0) {
            throw new IllegalArgumentException(
                    "Baris " + nomorBaris + ": total gaji tidak boleh negatif.");
        }
        return nilai;
    }
}
