import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Composite — unit organisasi (fakultas, program studi, laboratorium, biro,
 * atau Universitas itu sendiri sebagai root). Dapat berisi Leaf (Dosen/Staf)
 * maupun UnitOrganisasi lain secara bersarang tanpa batas kedalaman.
 *
 * Berisi KELIMA operasi penyesuaian struktur (slide 13):
 *   1. Penambahan  -> tambah()
 *   2. Penghapusan -> hapus()
 *   3. Pemindahan  -> pindahKe()
 *   4. Penggabungan-> gabungkan()
 *   5. Pemecahan   -> pecah()
 *
 * dan KEEMPAT teknik penyesuaian aman (slide 14):
 *   1. Aturan satu induk        -> tambah() selalu melepas dari induk lama
 *   2. Pencegahan siklus        -> pindahKe() mengecek adalahKeturunanDari()
 *   3. Cache + invalidasi berantai -> cacheGaji/cacheJumlah + invalidasi()
 *   4. DFS & BFS                -> tampilkan() (DFS) dan cari() (BFS, di induk)
 *
 * ---------------------------------------------------------------------------
 * PERBAIKAN 6 Des 2026 (disiapkan Munir untuk QueenNayr, PJ Bagian 1) —
 * 3 perbaikan wajib dari peninjauan 6 Des 2026, plus 1 perbaikan kecil:
 *   1. tambah(): menolak null DAN menolak penambahan leluhur (sebelumnya
 *      hanya menolak diri sendiri), supaya tidak terjadi siklus.
 *   2. gabungkan(): validasi dulu sebelum mutasi — menolak null, diri
 *      sendiri, dan leluhur dari this — supaya pohon tidak tertinggal
 *      setengah berubah.
 *   3. pecah(): tambah cek daftar null, anggota null, nama baru
 *      null/kosong, dan anggota yang disebut dua kali (duplikat).
 *      Validasi anak langsung sebelum mutasi sudah benar di versi
 *      QueenNayr dan dipertahankan.
 *   4. pindahKe(): menolak induk baru null (sebelumnya NPE).
 * Perilaku untuk input yang valid TIDAK berubah, dan angka demo tetap:
 * awal Rp72.700.000 / 14 pegawai, akhir Rp70.800.000 / 13 pegawai.
 * File ini BELUM dikompilasi (tidak ada JDK di mesin ini) — compile di
 * laptop dengan Java 17+ bersama KomponenOrganisasi.java, Dosen.java,
 * Staf.java, dan DemoStrukturOrganisasi.java versi QueenNayr.
 * Catatan: pindahKe() di sini sengaja TANPA anotasi @Override, supaya
 * file ini tetap bisa dikompilasi baik dengan KomponenOrganisasi.java
 * versi QueenNayr (pindahKe hanya ada di UnitOrganisasi) maupun versi
 * Munir (pindahKe juga dideklarasikan di Component).
 * ---------------------------------------------------------------------------
 */
public class UnitOrganisasi extends KomponenOrganisasi {

    private final List<KomponenOrganisasi> anak = new ArrayList<>();

    private Double cacheGaji = null;
    private Integer cacheJumlah = null;

    // Pembuktian cache: dinaikkan HANYA saat total benar-benar dihitung ulang
    // (cache miss), bukan saat diambil dari cache.
    private static int hitungRekalkulasi = 0;

    public UnitOrganisasi(String nama) {
        super(nama);
    }

    public static int getHitungRekalkulasi() {
        return hitungRekalkulasi;
    }

    // ---------- 1. Penambahan ----------
    public void tambah(KomponenOrganisasi k) {
        // PERBAIKAN (1): tolak null, dan tolak leluhur — sebelum ada mutasi.
        // this.adalahKeturunanDari(k) = true kalau k adalah leluhur dari this
        // (k ada di rantai induk ke atas). Menambah leluhur sebagai anak
        // akan membuat siklus: totalGaji()/tampilkan() StackOverflow.
        if (k == null) {
            throw new IllegalArgumentException("Tidak dapat menambahkan anak null.");
        }
        if (k == this) {
            throw new IllegalArgumentException("Tidak dapat menambahkan unit ke dirinya sendiri.");
        }
        if (this.adalahKeturunanDari(k)) {
            throw new IllegalArgumentException(
                "Penambahan ditolak: '" + k.getNama() + "' adalah leluhur dari '"
                + nama + "', akan membentuk SIKLUS.");
        }
        // Aturan satu induk: lepas dari induk lama dulu, baru pasang di sini,
        // supaya satu pegawai/unit TIDAK PERNAH terhitung ganda di dua induk.
        if (k.getInduk() != null) {
            k.getInduk().hapus(k);
        }
        anak.add(k);
        k.setInduk(this);
        invalidasi();
    }

    // ---------- 2. Penghapusan ----------
    public void hapus(KomponenOrganisasi k) {
        if (anak.remove(k)) {
            k.setInduk(null);
            invalidasi();
        }
    }

    // ---------- 3. Pemindahan (validasi dulu, baru mutasi) ----------
    public void pindahKe(UnitOrganisasi indukBaru) {
        // PERBAIKAN (4): tolak induk baru null dengan pesan yang jelas,
        // bukan NullPointerException.
        if (indukBaru == null) {
            throw new IllegalArgumentException("Induk baru tidak boleh null.");
        }
        if (indukBaru == this || indukBaru.adalahKeturunanDari(this)) {
            throw new IllegalArgumentException(
                "Pemindahan ditolak: '" + nama + "' tidak dapat dipindahkan ke dalam '"
                + indukBaru.getNama() + "' karena akan membentuk SIKLUS "
                + "(induk baru adalah keturunan dari unit yang dipindah)."
            );
        }
        indukBaru.tambah(this); // tambah() otomatis melepas dari induk lama
    }

    // ---------- 4. Penggabungan ----------
    /** Seluruh anak unitLain dipindah ke this, lalu unitLain (yang sudah kosong) dilepas dari induknya. */
    public void gabungkan(UnitOrganisasi unitLain) {
        // PERBAIKAN (2): validasi SEMUA dulu sebelum ada mutasi.
        // Sebelumnya, kalau unitLain adalah leluhur dari this (misal
        // prodiTI.gabungkan(fakTeknik)), anak-anak fakultas sudah dipindah
        // satu per satu, lalu saat giliran prodiTI sendiri dipindah,
        // tambah(this) melempar exception dan pohon tertinggal setengah berubah.
        if (unitLain == null) {
            throw new IllegalArgumentException("Tidak dapat menggabungkan dengan unit null.");
        }
        if (unitLain == this) {
            throw new IllegalArgumentException("Tidak dapat menggabungkan unit dengan dirinya sendiri.");
        }
        if (this.adalahKeturunanDari(unitLain)) {
            throw new IllegalArgumentException(
                "Penggabungan ditolak: '" + unitLain.getNama() + "' adalah leluhur dari '"
                + nama + "', akan membentuk SIKLUS.");
        }
        // Salin dulu ke list baru -> menghindari ConcurrentModificationException
        // karena tambah() memodifikasi list anak milik unitLain saat iterasi.
        List<KomponenOrganisasi> anakLain = new ArrayList<>(unitLain.anak);
        for (KomponenOrganisasi k : anakLain) {
            this.tambah(k);
        }
        if (unitLain.getInduk() != null) {
            unitLain.getInduk().hapus(unitLain);
        }
    }

    // ---------- 5. Pemecahan ----------
    /** Membentuk unit baru di bawah this, berisi sebagian anak this yang dipilih. */
    public UnitOrganisasi pecah(String namaBaru, List<KomponenOrganisasi> daftarAnak) {
        // PERBAIKAN (3): 4 cek baru, semuanya SEBELUM ada mutasi.
        if (daftarAnak == null) {
            throw new IllegalArgumentException("Pemecahan gagal: daftar anak tidak boleh null.");
        }
        if (namaBaru == null || namaBaru.isBlank()) {
            throw new IllegalArgumentException("Pemecahan gagal: nama unit baru tidak boleh kosong.");
        }
        Set<KomponenOrganisasi> sudahDilihat = new HashSet<>();
        for (KomponenOrganisasi k : daftarAnak) {
            if (k == null) {
                throw new IllegalArgumentException("Pemecahan gagal: daftar anak mengandung null.");
            }
            if (!sudahDilihat.add(k)) {
                throw new IllegalArgumentException(
                    "Pemecahan gagal: '" + k.getNama() + "' disebut dua kali dalam daftar anak.");
            }
        }
        // Cek yang sudah benar di versi QueenNayr: anak langsung, sebelum mutasi.
        for (KomponenOrganisasi k : daftarAnak) {
            if (k.getInduk() != this) {
                throw new IllegalArgumentException(
                    "Pemecahan gagal: '" + k.getNama() + "' bukan anak langsung dari '" + nama + "'."
                );
            }
        }
        UnitOrganisasi unitBaru = new UnitOrganisasi(namaBaru);
        this.tambah(unitBaru);
        for (KomponenOrganisasi k : new ArrayList<>(daftarAnak)) {
            unitBaru.tambah(k); // tambah() otomatis melepas k dari 'this'
        }
        return unitBaru;
    }

    // ---------- Enkapsulasi anak ----------
    @Override
    public List<KomponenOrganisasi> getAnak() {
        return Collections.unmodifiableList(anak);
    }

    // ---------- Operasi seragam, dengan cache ----------
    @Override
    public double totalGaji() {
        if (cacheGaji == null) {
            hitungRekalkulasi++;
            double total = 0;
            for (KomponenOrganisasi k : anak) {
                total += k.totalGaji();
            }
            cacheGaji = total;
        }
        return cacheGaji;
    }

    @Override
    public int jumlahPegawai() {
        if (cacheJumlah == null) {
            int total = 0;
            for (KomponenOrganisasi k : anak) {
                total += k.jumlahPegawai();
            }
            cacheJumlah = total;
        }
        return cacheJumlah;
    }

    /** Cache + invalidasi berantai: batalkan cache pada this, lalu teruskan ke leluhur hingga root. */
    private void invalidasi() {
        cacheGaji = null;
        cacheJumlah = null;
        if (induk != null) {
            induk.invalidasi();
        }
    }

    // ---------- Penelusuran DFS ----------
    @Override
    public void tampilkan(String indent) {
        System.out.println(indent + "+ " + nama + " [" + jumlahPegawai() + " pegawai, total "
            + formatRupiah(totalGaji()) + "]");
        for (KomponenOrganisasi k : anak) {
            k.tampilkan(indent + "  ");
        }
    }
}
