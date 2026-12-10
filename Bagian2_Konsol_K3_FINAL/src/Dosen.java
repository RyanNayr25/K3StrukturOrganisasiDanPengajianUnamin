/**
 * Leaf - pegawai dosen. Tidak punya anak, tidak pernah jadi induk.
 * Bagian Munir (bantu Bagian 1).
 *
 * totalGaji() = gaji pokok + tunjangan sertifikasi (gaji sendiri saja,
 * tanpa menjumlahkan anak, karena Leaf memang tidak punya anak).
 * jumlahPegawai() = 1 (dirinya sendiri).
 */
public class Dosen extends KomponenOrganisasi {
    private final String jabatanFungsional;
    private final double gajiPokok;
    private final double tunjanganSertifikasi;

    public Dosen(String nama, String jabatanFungsional, double gajiPokok, double tunjanganSertifikasi) {
        super(nama);
        this.jabatanFungsional = jabatanFungsional;
        this.gajiPokok = gajiPokok;
        this.tunjanganSertifikasi = tunjanganSertifikasi;
    }

    @Override
    public double totalGaji() {
        return gajiPokok + tunjanganSertifikasi;
    }

    @Override
    public int jumlahPegawai() {
        return 1;
    }

    @Override
    public void tampilkan(String indent) {
        System.out.println(indent + "- " + nama + " (Dosen, " + jabatanFungsional + ") : " + formatRupiah(totalGaji()));
    }
}
