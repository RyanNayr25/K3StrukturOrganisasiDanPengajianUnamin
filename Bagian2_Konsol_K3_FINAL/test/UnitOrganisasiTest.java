import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 15 kasus uji JUnit 5 untuk K3 — Bagian 3 (Munir).
 * Ditulis ulang mengikuti nama kelas/method versi QueenNayr (final basis):
 * KomponenOrganisasi, UnitOrganisasi, gabungkan(), totalGaji() double.
 * Uji JUnit lama (UnitTest.java, paket unamin, totalGaji() long) TIDAK bisa
 * dipakai langsung — jangan dicampur dengan file ini.
 *
 * 11 uji pertama memindahkan cakupan uji lama ke API baru; 4 uji terakhir
 * membuktikan 3 perbaikan wajib + pindahKe(null) di UnitOrganisasi.java
 * yang sudah diperbaiki (6 Des 2026). Keempat uji itu GAGAL pada versi
 * QueenNayr yang belum diperbaiki — itu memang tujuannya.
 *
 * Data awal di setiap uji (dibangun ulang oleh pohonAwal(), tanpa paket):
 * UNAMIN Rp49.200.000 / 8 pegawai; Teknik Rp31.400.000 / 5;
 * Informatika Rp18.200.000 / 3; Sistem Informasi Rp13.200.000 / 2;
 * Ekonomi/Manajemen Rp17.800.000 / 3.
 *   Dosen A: 6.500.000 + 1.500.000 = 8.000.000; Dosen B: 5.200.000 + 1.000.000 = 6.200.000
 *   Staf A: 3.200.000 + 800.000 = 4.000.000; Dosen C: 7.800.000 + 2.000.000 = 9.800.000
 *   Staf B: 2.800.000 + 600.000 = 3.400.000; Dosen D: 5.000.000 + 900.000 = 5.900.000
 *   Dosen E: 6.000.000 + 1.500.000 = 7.500.000; Staf C: 3.500.000 + 900.000 = 4.400.000
 *
 * Cara menjalankan (Java 17+, di laptop — mesin ini tidak punya JDK, jadi
 * file ini BELUM dikompilasi di sini): letakkan file ini satu folder dengan
 * KomponenOrganisasi.java, Dosen.java, Staf.java, UnitOrganisasi.java
 * (versi sudah diperbaiki), dan DemoStrukturOrganisasi.java, lalu compile
 * dengan junit-jupiter di classpath, misal:
 *   javac -cp junit-jupiter-api-5.x.jar -d out *.java
 *   java -jar junit-platform-console-standalone-*.jar -cp out --scan-classpath
 */
class UnitOrganisasiTest {

    /** Pohon kecil untuk tiap uji: {unamin, teknik, informatika, sistemInformasi, manajemen, ekonomi}. */
    private UnitOrganisasi[] pohonAwal() {
        UnitOrganisasi unamin = new UnitOrganisasi("UNAMIN");
        UnitOrganisasi teknik = new UnitOrganisasi("Fakultas Teknik");
        UnitOrganisasi ekonomi = new UnitOrganisasi("Fakultas Ekonomi");
        UnitOrganisasi informatika = new UnitOrganisasi("Prodi Teknik Informatika");
        UnitOrganisasi sistemInformasi = new UnitOrganisasi("Prodi Sistem Informasi");
        UnitOrganisasi manajemen = new UnitOrganisasi("Prodi Manajemen");

        informatika.tambah(new Dosen("Dosen A", "Lektor", 6_500_000, 1_500_000));
        informatika.tambah(new Dosen("Dosen B", "Asisten Ahli", 5_200_000, 1_000_000));
        informatika.tambah(new Staf("Staf A", "III/a", 3_200_000, 800_000));
        sistemInformasi.tambah(new Dosen("Dosen C", "Lektor Kepala", 7_800_000, 2_000_000));
        sistemInformasi.tambah(new Staf("Staf B", "II/c", 2_800_000, 600_000));
        manajemen.tambah(new Dosen("Dosen D", "Asisten Ahli", 5_000_000, 900_000));
        manajemen.tambah(new Dosen("Dosen E", "Lektor", 6_000_000, 1_500_000));
        manajemen.tambah(new Staf("Staf C", "III/b", 3_500_000, 900_000));

        teknik.tambah(informatika);
        teknik.tambah(sistemInformasi);
        ekonomi.tambah(manajemen);
        unamin.tambah(teknik);
        unamin.tambah(ekonomi);
        return new UnitOrganisasi[]{unamin, teknik, informatika, sistemInformasi, manajemen, ekonomi};
    }

    @Test
    void totalGajiDanJumlahPegawaiAwalBenar() {
        UnitOrganisasi unamin = pohonAwal()[0];
        assertEquals(49_200_000.0, unamin.totalGaji(), 0.001);
        assertEquals(8, unamin.jumlahPegawai());
    }

    @Test
    void tambahLeafMemperbaruiTotal() {
        UnitOrganisasi[] p = pohonAwal();
        p[2].tambah(new Dosen("Dosen F", "Asisten Ahli", 5_200_000, 1_000_000));
        assertEquals(55_400_000.0, p[0].totalGaji(), 0.001);
        assertEquals(9, p[0].jumlahPegawai());
    }

    @Test
    void tambahMelepasDariIndukLamaSehinggaTidakTerhitungGanda() {
        UnitOrganisasi[] p = pohonAwal();
        // Dosen A pindah dari Informatika ke Sistem Informasi lewat tambah().
        KomponenOrganisasi dosenA = p[2].getAnak().get(0);
        p[3].tambah(dosenA);
        assertEquals(10_200_000.0, p[2].totalGaji(), 0.001); // 18,2jt - 8jt
        assertEquals(21_200_000.0, p[3].totalGaji(), 0.001); // 13,2jt + 8jt
        assertEquals(49_200_000.0, p[0].totalGaji(), 0.001); // total UNAMIN tetap
        assertEquals(p[3], dosenA.getInduk());
    }

    @Test
    void objekTidakMunculDiDuaInduk() {
        UnitOrganisasi[] p = pohonAwal();
        KomponenOrganisasi dosenA = p[2].getAnak().get(0);
        p[3].tambah(dosenA);
        assertTrue(p[2].getAnak().stream().noneMatch(c -> c == dosenA));
        assertTrue(p[3].getAnak().stream().anyMatch(c -> c == dosenA));
    }

    @Test
    void pindahMembentukSiklusDitolakDanStrukturTidakBerubah() {
        UnitOrganisasi[] p = pohonAwal();
        assertThrows(IllegalArgumentException.class, () -> p[1].pindahKe(p[2]));
        assertEquals(49_200_000.0, p[0].totalGaji(), 0.001);
        assertEquals(8, p[0].jumlahPegawai());
        assertEquals(p[0], p[1].getInduk()); // Teknik tetap anak UNAMIN
    }

    @Test
    void cacheBenarSetelahTambahDanHapus() {
        UnitOrganisasi[] p = pohonAwal();
        assertEquals(49_200_000.0, p[0].totalGaji(), 0.001); // isi cache dulu
        p[2].tambah(new Dosen("Dosen F", "Asisten Ahli", 5_200_000, 1_000_000));
        assertEquals(55_400_000.0, p[0].totalGaji(), 0.001); // cache harus diperbarui
        p[1].hapus(p[3]); // hapus subtree Sistem Informasi (13,2jt)
        assertEquals(42_200_000.0, p[0].totalGaji(), 0.001);
        assertEquals(7, p[0].jumlahPegawai());
    }

    @Test
    void cacheBenarSetelahPindah() {
        UnitOrganisasi[] p = pohonAwal();
        assertEquals(49_200_000.0, p[0].totalGaji(), 0.001); // isi cache dulu
        p[4].pindahKe(p[1]); // Manajemen pindah Ekonomi -> Teknik
        assertEquals(49_200_000.0, p[0].totalGaji(), 0.001); // total tetap, cache valid
        assertEquals(49_200_000.0, p[1].totalGaji(), 0.001); // Teknik kini 31,4jt + 17,8jt
        assertEquals(0, p[5].jumlahPegawai()); // Ekonomi tinggal 0 pegawai
    }

    @Test
    void gabungkanMempertahankanTotalDanMelepasUnitLama() {
        UnitOrganisasi[] p = pohonAwal();
        UnitOrganisasi teknik = p[1];
        UnitOrganisasi ekonomi = p[5];
        teknik.gabungkan(ekonomi);
        assertEquals(49_200_000.0, p[0].totalGaji(), 0.001);
        assertEquals(8, p[0].jumlahPegawai());
        assertNull(ekonomi.getInduk()); // Ekonomi sudah dilepas dari UNAMIN
        assertEquals(teknik, p[4].getInduk()); // Manajemen kini di bawah Teknik
    }

    @Test
    void pecahMempertahankanTotal() {
        UnitOrganisasi[] p = pohonAwal();
        UnitOrganisasi baru = p[1].pecah("Fakultas Teknik Baru", List.of(p[3]));
        assertEquals(49_200_000.0, p[0].totalGaji(), 0.001);
        assertEquals(8, p[0].jumlahPegawai());
        assertEquals(p[1], baru.getInduk());
        assertEquals(baru, p[3].getInduk());
        assertEquals(13_200_000.0, baru.totalGaji(), 0.001);
    }

    @Test
    void bfsMenemukanSimpulTerdekatDanMengembalikanNullJikaTidakAda() {
        UnitOrganisasi unamin = pohonAwal()[0];
        assertEquals("Prodi Manajemen", unamin.cari("Prodi Manajemen").getNama());
        assertEquals("Dosen A", unamin.cari("Dosen A").getNama());
        assertNull(unamin.cari("Tidak Ada"));
    }

    @Test
    void getAnakTidakDapatDiubahDariLuar() {
        UnitOrganisasi unamin = pohonAwal()[0];
        assertThrows(UnsupportedOperationException.class,
                () -> unamin.getAnak().add(new Dosen("Dosen X", "Lektor", 1_000_000, 0)));
    }

    // ---------- 4 uji baru: membuktikan perbaikan UnitOrganisasi.java ----------

    @Test
    void tambahLeluhurDitolakDanStrukturTidakBerubah() {
        UnitOrganisasi[] p = pohonAwal();
        // Teknik adalah leluhur Informatika; menambahkannya sebagai anak
        // akan membentuk siklus. Versi lama: tidak dicek -> StackOverflow.
        assertThrows(IllegalArgumentException.class, () -> p[2].tambah(p[1]));
        assertEquals(p[1], p[2].getInduk()); // Informatika tetap anak Teknik
        assertEquals(p[0], p[1].getInduk()); // Teknik tetap anak UNAMIN
        assertEquals(49_200_000.0, p[0].totalGaji(), 0.001);
    }

    @Test
    void gabungkanLeluhurDitolakDanTidakSetengahBerubah() {
        UnitOrganisasi[] p = pohonAwal();
        // Teknik adalah leluhur Informatika. Versi lama: anak Teknik sudah
        // dipindah satu per satu sebelum gagal di tengah jalan.
        assertThrows(IllegalArgumentException.class, () -> p[2].gabungkan(p[1]));
        assertEquals(31_400_000.0, p[1].totalGaji(), 0.001); // Teknik utuh
        assertEquals(p[1], p[2].getInduk());
        assertEquals(p[1], p[3].getInduk()); // Sistem Informasi belum pindah
        assertEquals(49_200_000.0, p[0].totalGaji(), 0.001);
    }

    @Test
    void pecahMenolakInputTidakValid() {
        UnitOrganisasi[] p = pohonAwal();
        KomponenOrganisasi dosenA = p[2].getAnak().get(0);
        assertThrows(IllegalArgumentException.class, () -> p[2].pecah("Unit Baru", null));
        assertThrows(IllegalArgumentException.class, () -> p[2].pecah(null, List.of(dosenA)));
        assertThrows(IllegalArgumentException.class, () -> p[2].pecah("   ", List.of(dosenA)));
        List<KomponenOrganisasi> berisiNull = new ArrayList<>(List.of(dosenA));
        berisiNull.add(null);
        assertThrows(IllegalArgumentException.class, () -> p[2].pecah("Unit Baru", berisiNull));
        assertThrows(IllegalArgumentException.class,
                () -> p[2].pecah("Unit Baru", List.of(dosenA, dosenA))); // duplikat
        assertEquals(49_200_000.0, p[0].totalGaji(), 0.001); // tidak ada yang berubah
        assertEquals(3, p[2].jumlahPegawai());
    }

    @Test
    void pindahKeNullDitolakBukanNPE() {
        UnitOrganisasi[] p = pohonAwal();
        assertThrows(IllegalArgumentException.class, () -> p[1].pindahKe(null));
        assertEquals(p[0], p[1].getInduk());
    }
}
