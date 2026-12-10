/**
 * Leaf - pegawai tenaga kependidikan (staf). Tidak punya anak, tidak pernah jadi induk.
 * Bagian Munir (bantu Bagian 1).
 *
 * totalGaji() = gaji pokok + tunjangan kinerja (gaji sendiri saja,
 * tanpa menjumlahkan anak, karena Leaf memang tidak punya anak).
 * jumlahPegawai() = 1 (dirinya sendiri).
 */
public class Staf extends KomponenOrganisasi {
    private final String golongan;
    private final double gajiPokok;
    private final double tunjanganKinerja;

    public Staf(String nama, String golongan, double gajiPokok, double tunjanganKinerja) {
        super(nama);
        this.golongan = golongan;
        this.gajiPokok = gajiPokok;
        this.tunjanganKinerja = tunjanganKinerja;
    }

    @Override
    public double totalGaji() {
        return gajiPokok + tunjanganKinerja;
    }

    @Override
    public int jumlahPegawai() {
        return 1;
    }

    @Override
    public void tampilkan(String indent) {
        System.out.println(indent + "- " + nama + " (Staf, Gol. " + golongan + ") : " + formatRupiah(totalGaji()));
    }
}
