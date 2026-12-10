/**
 * DataAwal — Bagian 2 (Antarmuka &amp; Data), studi kasus K3.
 *
 * Membangun pohon awal PERSIS seperti DemoStrukturOrganisasi.java
 * (bagian "Bangun struktur awal", sebelum skenario a-e): 25 simpul,
 * 11 unit + 14 pegawai, nama dan gaji yang sama persis, urutan
 * tambah() yang sama. Total awal: Rp72.700.000 / 14 pegawai.
 *
 * File ini TIDAK mengubah Bagian 1: hanya memanggil konstruktor dan
 * tambah() yang sudah ada. MenuKonsol memakai class ini untuk
 * "Muat ulang data awal" (reset), supaya demo selalu bisa diulang
 * dari kondisi awal yang sama.
 */
public class DataAwal {

    /** Membangun dan mengembalikan root pohon awal (Universitas). */
    public static UnitOrganisasi bangunStrukturAwal() {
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

        return universitas;
    }
}
