import java.util.ArrayList;
import java.util.List;

/**
 * Verifikasi manual terhadap kode di test/UnitOrganisasiTest.java.
 *
 * Mesin CI/lab tempat laporan ini disusun tidak memiliki akses jaringan ke
 * Maven Central (diblokir oleh proxy), sehingga pustaka junit-jupiter tidak
 * dapat diunduh dan ke-15 anotasi @Test tidak dapat dijalankan oleh JUnit
 * Platform di sini. Untuk tetap memverifikasi KODE PRODUKSI yang sama
 * (bukan mengklaim tanpa bukti), skenario dan nilai assert yang identik
 * dengan UnitOrganisasiTest.java ditulis ulang di sini sebagai perbandingan
 * if/else manual yang mencetak LULUS/GAGAL, tanpa framework JUnit.
 * Jalankan kembali dengan JUnit asli di laptop (lihat perintah di
 * UnitOrganisasiTest.java) untuk hasil resmi.
 */
public class VerifikasiUjiManual {

    static int lulus = 0;
    static int gagal = 0;

    public static void main(String[] args) {
        totalGajiDanJumlahPegawaiAwalBenar();
        tambahLeafMemperbaruiTotal();
        tambahMelepasDariIndukLamaSehinggaTidakTerhitungGanda();
        objekTidakMunculDiDuaInduk();
        pindahMembentukSiklusDitolakDanStrukturTidakBerubah();
        cacheBenarSetelahTambahDanHapus();
        cacheBenarSetelahPindah();
        gabungkanMempertahankanTotalDanMelepasUnitLama();
        pecahMempertahankanTotal();
        bfsMenemukanSimpulTerdekatDanMengembalikanNullJikaTidakAda();
        getAnakTidakDapatDiubahDariLuar();
        tambahLeluhurDitolakDanStrukturTidakBerubah();
        gabungkanLeluhurDitolakDanTidakSetengahBerubah();
        pecahMenolakInputTidakValid();
        pindahKeNullDitolakBukanNPE();

        System.out.println();
        System.out.println("=== HASIL: " + lulus + " LULUS, " + gagal + " GAGAL (dari 15 kasus uji) ===");
    }

    private static UnitOrganisasi[] pohonAwal() {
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

    private static void cek(String namaUji, boolean kondisi, String detail) {
        if (kondisi) {
            lulus++;
            System.out.println("LULUS  - " + namaUji);
        } else {
            gagal++;
            System.out.println("GAGAL  - " + namaUji + "  (" + detail + ")");
        }
    }

    private static boolean dekat(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    static void totalGajiDanJumlahPegawaiAwalBenar() {
        UnitOrganisasi unamin = pohonAwal()[0];
        cek("totalGajiDanJumlahPegawaiAwalBenar",
            dekat(49_200_000.0, unamin.totalGaji()) && unamin.jumlahPegawai() == 8,
            "totalGaji=" + unamin.totalGaji() + " jumlahPegawai=" + unamin.jumlahPegawai());
    }

    static void tambahLeafMemperbaruiTotal() {
        UnitOrganisasi[] p = pohonAwal();
        p[2].tambah(new Dosen("Dosen F", "Asisten Ahli", 5_200_000, 1_000_000));
        cek("tambahLeafMemperbaruiTotal",
            dekat(55_400_000.0, p[0].totalGaji()) && p[0].jumlahPegawai() == 9,
            "totalGaji=" + p[0].totalGaji() + " jumlahPegawai=" + p[0].jumlahPegawai());
    }

    static void tambahMelepasDariIndukLamaSehinggaTidakTerhitungGanda() {
        UnitOrganisasi[] p = pohonAwal();
        KomponenOrganisasi dosenA = p[2].getAnak().get(0);
        p[3].tambah(dosenA);
        boolean ok = dekat(10_200_000.0, p[2].totalGaji())
            && dekat(21_200_000.0, p[3].totalGaji())
            && dekat(49_200_000.0, p[0].totalGaji())
            && p[3].equals(dosenA.getInduk());
        cek("tambahMelepasDariIndukLamaSehinggaTidakTerhitungGanda", ok,
            "informatika=" + p[2].totalGaji() + " sistemInformasi=" + p[3].totalGaji());
    }

    static void objekTidakMunculDiDuaInduk() {
        UnitOrganisasi[] p = pohonAwal();
        KomponenOrganisasi dosenA = p[2].getAnak().get(0);
        p[3].tambah(dosenA);
        boolean ok = p[2].getAnak().stream().noneMatch(c -> c == dosenA)
            && p[3].getAnak().stream().anyMatch(c -> c == dosenA);
        cek("objekTidakMunculDiDuaInduk", ok, "");
    }

    static void pindahMembentukSiklusDitolakDanStrukturTidakBerubah() {
        UnitOrganisasi[] p = pohonAwal();
        boolean ditolak;
        try {
            p[1].pindahKe(p[2]);
            ditolak = false;
        } catch (IllegalArgumentException e) {
            ditolak = true;
        }
        boolean ok = ditolak && dekat(49_200_000.0, p[0].totalGaji())
            && p[0].jumlahPegawai() == 8 && p[0].equals(p[1].getInduk());
        cek("pindahMembentukSiklusDitolakDanStrukturTidakBerubah", ok, "ditolak=" + ditolak);
    }

    static void cacheBenarSetelahTambahDanHapus() {
        UnitOrganisasi[] p = pohonAwal();
        boolean ok1 = dekat(49_200_000.0, p[0].totalGaji());
        p[2].tambah(new Dosen("Dosen F", "Asisten Ahli", 5_200_000, 1_000_000));
        boolean ok2 = dekat(55_400_000.0, p[0].totalGaji());
        p[1].hapus(p[3]);
        boolean ok3 = dekat(42_200_000.0, p[0].totalGaji()) && p[0].jumlahPegawai() == 7;
        cek("cacheBenarSetelahTambahDanHapus", ok1 && ok2 && ok3,
            "akhir=" + p[0].totalGaji() + "/" + p[0].jumlahPegawai());
    }

    static void cacheBenarSetelahPindah() {
        UnitOrganisasi[] p = pohonAwal();
        boolean ok1 = dekat(49_200_000.0, p[0].totalGaji());
        p[4].pindahKe(p[1]);
        boolean ok2 = dekat(49_200_000.0, p[0].totalGaji());
        boolean ok3 = dekat(49_200_000.0, p[1].totalGaji());
        boolean ok4 = p[5].jumlahPegawai() == 0;
        cek("cacheBenarSetelahPindah", ok1 && ok2 && ok3 && ok4,
            "teknik=" + p[1].totalGaji() + " ekonomi.jumlah=" + p[5].jumlahPegawai());
    }

    static void gabungkanMempertahankanTotalDanMelepasUnitLama() {
        UnitOrganisasi[] p = pohonAwal();
        UnitOrganisasi teknik = p[1];
        UnitOrganisasi ekonomi = p[5];
        teknik.gabungkan(ekonomi);
        boolean ok = dekat(49_200_000.0, p[0].totalGaji()) && p[0].jumlahPegawai() == 8
            && ekonomi.getInduk() == null && teknik.equals(p[4].getInduk());
        cek("gabungkanMempertahankanTotalDanMelepasUnitLama", ok,
            "ekonomi.induk=" + ekonomi.getInduk());
    }

    static void pecahMempertahankanTotal() {
        UnitOrganisasi[] p = pohonAwal();
        UnitOrganisasi baru = p[1].pecah("Fakultas Teknik Baru", List.of(p[3]));
        boolean ok = dekat(49_200_000.0, p[0].totalGaji()) && p[0].jumlahPegawai() == 8
            && p[1].equals(baru.getInduk()) && baru.equals(p[3].getInduk())
            && dekat(13_200_000.0, baru.totalGaji());
        cek("pecahMempertahankanTotal", ok, "baru.totalGaji=" + baru.totalGaji());
    }

    static void bfsMenemukanSimpulTerdekatDanMengembalikanNullJikaTidakAda() {
        UnitOrganisasi unamin = pohonAwal()[0];
        boolean ok = "Prodi Manajemen".equals(unamin.cari("Prodi Manajemen").getNama())
            && "Dosen A".equals(unamin.cari("Dosen A").getNama())
            && unamin.cari("Tidak Ada") == null;
        cek("bfsMenemukanSimpulTerdekatDanMengembalikanNullJikaTidakAda", ok, "");
    }

    static void getAnakTidakDapatDiubahDariLuar() {
        UnitOrganisasi unamin = pohonAwal()[0];
        boolean dilempar;
        try {
            unamin.getAnak().add(new Dosen("Dosen X", "Lektor", 1_000_000, 0));
            dilempar = false;
        } catch (UnsupportedOperationException e) {
            dilempar = true;
        }
        cek("getAnakTidakDapatDiubahDariLuar", dilempar, "dilempar=" + dilempar);
    }

    static void tambahLeluhurDitolakDanStrukturTidakBerubah() {
        UnitOrganisasi[] p = pohonAwal();
        boolean ditolak;
        try {
            p[2].tambah(p[1]);
            ditolak = false;
        } catch (IllegalArgumentException e) {
            ditolak = true;
        }
        boolean ok = ditolak && p[1].equals(p[2].getInduk()) && p[0].equals(p[1].getInduk())
            && dekat(49_200_000.0, p[0].totalGaji());
        cek("tambahLeluhurDitolakDanStrukturTidakBerubah", ok, "ditolak=" + ditolak);
    }

    static void gabungkanLeluhurDitolakDanTidakSetengahBerubah() {
        UnitOrganisasi[] p = pohonAwal();
        boolean ditolak;
        try {
            p[2].gabungkan(p[1]);
            ditolak = false;
        } catch (IllegalArgumentException e) {
            ditolak = true;
        }
        boolean ok = ditolak && dekat(31_400_000.0, p[1].totalGaji())
            && p[1].equals(p[2].getInduk()) && p[1].equals(p[3].getInduk())
            && dekat(49_200_000.0, p[0].totalGaji());
        cek("gabungkanLeluhurDitolakDanTidakSetengahBerubah", ok,
            "ditolak=" + ditolak + " teknik=" + p[1].totalGaji());
    }

    static void pecahMenolakInputTidakValid() {
        UnitOrganisasi[] p = pohonAwal();
        KomponenOrganisasi dosenA = p[2].getAnak().get(0);
        int ditolakCount = 0;
        try { p[2].pecah("Unit Baru", null); } catch (IllegalArgumentException e) { ditolakCount++; }
        try { p[2].pecah(null, List.of(dosenA)); } catch (IllegalArgumentException e) { ditolakCount++; }
        try { p[2].pecah("   ", List.of(dosenA)); } catch (IllegalArgumentException e) { ditolakCount++; }
        List<KomponenOrganisasi> berisiNull = new ArrayList<>(List.of(dosenA));
        berisiNull.add(null);
        try { p[2].pecah("Unit Baru", berisiNull); } catch (IllegalArgumentException e) { ditolakCount++; }
        try { p[2].pecah("Unit Baru", List.of(dosenA, dosenA)); } catch (IllegalArgumentException e) { ditolakCount++; }
        boolean ok = ditolakCount == 5 && dekat(49_200_000.0, p[0].totalGaji()) && p[2].jumlahPegawai() == 3;
        cek("pecahMenolakInputTidakValid", ok, "ditolakCount=" + ditolakCount);
    }

    static void pindahKeNullDitolakBukanNPE() {
        UnitOrganisasi[] p = pohonAwal();
        boolean ditolakBenar;
        try {
            p[1].pindahKe(null);
            ditolakBenar = false;
        } catch (IllegalArgumentException e) {
            ditolakBenar = true;
        } catch (NullPointerException e) {
            ditolakBenar = false;
        }
        boolean ok = ditolakBenar && p[0].equals(p[1].getInduk());
        cek("pindahKeNullDitolakBukanNPE", ok, "ditolakBenar=" + ditolakBenar);
    }
}
