import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Component (abstract) - kontrak bersama untuk Leaf (Dosen, Staf) dan
 * Composite (UnitOrganisasi) pada pohon struktur organisasi & penggajian.
 *
 * Bagian Munir (bantu Bagian 1, PJ Utama: QueenNayr):
 * file ini, Dosen.java, Staf.java, dan tampilkan() DFS di UnitOrganisasi.
 *
 * Pendekatan yang dipakai adalah pendekatan AMAN (safety): tambah()/hapus()
 * HANYA dideklarasikan di UnitOrganisasi (Composite), bukan di sini. Dengan
 * begitu Leaf tidak pernah perlu melempar UnsupportedOperationException, dan
 * kompiler langsung menolak kode yang keliru memanggil tambah() pada Leaf -
 * sesuai Liskov Substitution Principle & Interface Segregation Principle.
 *
 * Dua perbaikan kecil dari versi teman (QueenNayr) yang dipertahankan di
 * sini, supaya mudah dijelaskan saat tanya jawab:
 *  1. Konstruktor menolak nama null/kosong, supaya cari() tidak NPE
 *     karena ada simpul tanpa nama.
 *  2. pindahKe() dideklarasikan di sini (Component), bukan hanya di
 *     UnitOrganisasi, supaya Dosen/Staf juga bisa pindah ke induk lain.
 *     UnitOrganisasi tetap boleh meng-override-nya dengan logika yang sama.
 *     Validasi dulu, baru mutasi: tolak jika induk baru null, diri sendiri,
 *     atau keturunan dari simpul ini (akan membentuk siklus).
 */
public abstract class KomponenOrganisasi {
    protected final String nama;
    // Referensi induk bertipe UnitOrganisasi (bukan KomponenOrganisasi),
    // karena hanya Composite yang pernah berperan sebagai induk. Ini
    // menghilangkan kebutuhan cast/instanceof di seluruh kode.
    protected UnitOrganisasi induk;

    protected KomponenOrganisasi(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama;
    }

    public String getNama() {
        return nama;
    }

    public UnitOrganisasi getInduk() {
        return induk;
    }

    void setInduk(UnitOrganisasi induk) {
        this.induk = induk;
    }

    // ---------- Operasi seragam (dua operasi, sesuai domain K3) ----------
    public abstract double totalGaji();

    public abstract int jumlahPegawai();

    // ---------- Penelusuran DFS (indentasi sesuai kedalaman) ----------
    public abstract void tampilkan(String indent);

    /**
     * Daftar anak langsung. Leaf tidak memiliki anak sehingga method ini
     * TIDAK perlu di-override olehnya - cukup kembalikan daftar kosong.
     * Dengan pola ini, cari() di bawah bekerja seragam untuk Leaf maupun
     * Composite TANPA instanceof.
     */
    public List<KomponenOrganisasi> getAnak() {
        return Collections.emptyList();
    }

    /** Pencegahan siklus: true jika x adalah leluhur (induk/induk-dari-induk/...) dari this. */
    public boolean adalahKeturunanDari(KomponenOrganisasi x) {
        for (UnitOrganisasi p = this.induk; p != null; p = p.getInduk()) {
            if (p == x) return true;
        }
        return false;
    }

    /**
     * Pemindahan ke induk baru. Validasi dulu, baru mutasi.
     * Pemindahan sendiri dilakukan lewat UnitOrganisasi.tambah(),
     * yang sudah melepas simpul dari induk lama.
     */
    public void pindahKe(UnitOrganisasi indukBaru) {
        if (indukBaru == null) {
            throw new IllegalArgumentException("Induk baru tidak boleh null");
        }
        if (indukBaru == this) {
            throw new IllegalArgumentException("Tidak boleh pindah ke diri sendiri");
        }
        if (indukBaru.adalahKeturunanDari(this)) {
            throw new IllegalArgumentException(
                    "Pemindahan ditolak: '" + indukBaru.getNama()
                    + "' adalah keturunan dari '" + nama + "', akan membentuk siklus");
        }
        indukBaru.tambah(this);
    }

    /** Penelusuran BFS: mencari simpul terdekat dari root dengan nama tertentu. */
    public KomponenOrganisasi cari(String namaDicari) {
        Deque<KomponenOrganisasi> antrian = new ArrayDeque<>();
        antrian.add(this);
        while (!antrian.isEmpty()) {
            KomponenOrganisasi node = antrian.poll(); // ambil dari depan -> ciri khas BFS
            if (node.getNama().equals(namaDicari)) {
                return node;
            }
            antrian.addAll(node.getAnak()); // masukkan seluruh anak ke belakang antrian
        }
        return null;
    }

    protected static String formatRupiah(double angka) {
        return String.format("Rp%,.0f", angka);
    }
}
