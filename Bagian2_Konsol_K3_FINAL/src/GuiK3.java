import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

/**
 * GuiK3 — tampilan GUI (Swing + JTree) untuk studi kasus K3.
 *
 * Dibuat 9 Des 2026 atas permintaan dosen pengampu untuk video presentasi:
 * dosen meminta hasil tampilan GUI. Kelompok sebelumnya memakai menu
 * konsol (MenuKonsol.java); GUI ini adalah TAMBAHAN, bukan pengganti —
 * menu konsol tetap ada dan tetap berfungsi.
 *
 * GUI ini memakai kelas Bagian 1 yang sama (KomponenOrganisasi,
 * UnitOrganisasi, Dosen, Staf) dan kelas Bagian 2 yang sama (DataAwal,
 * PenyimpananStruktur). Tidak ada logika struktur yang diduplikasi di
 * sini: semua operasi (tambah, hapus, pindahKe, gabungkan, pecah, cari)
 * memanggil method Bagian 1, dan JTree diperbarui dengan membangun
 * ulang model dari root setiap kali struktur berubah (setRoot +
 * expandRow), sesuai arahan lembar tugas (reload saat struktur berubah).
 *
 * Validasi mengikuti MenuKonsol: nama kosong ditolak, nama yang tidak
 * ditemukan dilaporkan, angka bukan angka / negatif ditolak, dan
 * IllegalArgumentException dari Bagian 1 (siklus, duplikat, dsb.)
 * ditampilkan sebagai dialog "Gagal: ..." — TIDAK PERNAH ada stack
 * trace yang bocor ke pengguna.
 *
 * Jenis simpul hanya dibedakan untuk LABEL tampilan
 * (getClass().getSimpleName()), bukan untuk operasi seragam — sama
 * seperti PenyimpananStruktur yang memakai getClass() hanya sebagai
 * penanda jenis berkas.
 *
 * Compile & jalankan (Java 17+):
 *   javac -d out src/*.java
 *   java -cp out GuiK3
 */
public class GuiK3 extends JFrame {

    private UnitOrganisasi akar;
    private final JTree pohon;
    private final DefaultTreeModel model;
    private final JLabel labelTotal;

    public GuiK3() {
        super("Struktur Organisasi & Penggajian UNAMIN (K3) — GUI");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        akar = DataAwal.bangunStrukturAwal();

        JLabel judul = new JLabel(
                "Struktur Organisasi & Penggajian UNAMIN — Composite Pattern (K3)",
                JLabel.CENTER);
        judul.setFont(judul.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        labelTotal = new JLabel("", JLabel.CENTER);
        labelTotal.setFont(labelTotal.getFont().deriveFont(13f));
        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(judul, BorderLayout.NORTH);
        panelAtas.add(labelTotal, BorderLayout.SOUTH);
        add(panelAtas, BorderLayout.NORTH);

        model = new DefaultTreeModel(bangunNode(akar));
        pohon = new JTree(model);
        pohon.setShowsRootHandles(true);
        pohon.setRootVisible(true);
        add(new JScrollPane(pohon), BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new GridLayout(2, 6, 6, 6));
        tambahTombol(panelTombol, "Tambah Unit", e -> tambahUnit());
        tambahTombol(panelTombol, "Tambah Pegawai", e -> tambahPegawai());
        tambahTombol(panelTombol, "Hapus", e -> hapusSimpul());
        tambahTombol(panelTombol, "Pindah", e -> pindahSimpul());
        tambahTombol(panelTombol, "Gabung", e -> gabungkanUnit());
        tambahTombol(panelTombol, "Pecah", e -> pecahUnit());
        tambahTombol(panelTombol, "Cari (BFS)", e -> cariSimpul());
        tambahTombol(panelTombol, "Simpan", e -> simpan());
        tambahTombol(panelTombol, "Muat", e -> muat());
        tambahTombol(panelTombol, "Reset Data Awal", e -> reset());
        tambahTombol(panelTombol, "Keluar", e -> dispose());
        JLabel status = new JLabel(
                "Klik tombol operasi, lalu isi nama persis seperti di pohon. "
                + "Data awal: 25 simpul (11 unit + 14 pegawai).",
                JLabel.CENTER);
        JPanel panelBawah = new JPanel(new BorderLayout(4, 4));
        panelBawah.add(panelTombol, BorderLayout.CENTER);
        panelBawah.add(status, BorderLayout.SOUTH);
        add(panelBawah, BorderLayout.SOUTH);

        segarkan();
    }

    private void tambahTombol(JPanel panel, String teks,
            java.awt.event.ActionListener aksi) {
        JButton tombol = new JButton(teks);
        tombol.addActionListener(aksi);
        panel.add(tombol);
    }

    // ---------- Bangun & segarkan JTree ----------

    /** Label satu simpul untuk JTree (hanya tampilan, bukan operasi). */
    private static String label(KomponenOrganisasi simpul) {
        if (simpul.getClass() == UnitOrganisasi.class) {
            return simpul.getNama() + "  [" + simpul.jumlahPegawai()
                    + " pegawai, total " + formatRupiah(simpul.totalGaji()) + "]";
        }
        return simpul.getNama() + " (" + simpul.getClass().getSimpleName()
                + ") : " + formatRupiah(simpul.totalGaji());
    }

    /** Membangun node JTree dari pohon Bagian 1 (DFS lewat getAnak()). */
    private static DefaultMutableTreeNode bangunNode(KomponenOrganisasi simpul) {
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(label(simpul));
        for (KomponenOrganisasi anak : simpul.getAnak()) {
            node.add(bangunNode(anak));
        }
        return node;
    }

    /** Membangun ulang model JTree dari root dan memperbarui total. */
    private void segarkan() {
        model.setRoot(bangunNode(akar));
        for (int i = 0; i < pohon.getRowCount(); i++) {
            pohon.expandRow(i);
        }
        labelTotal.setText("Total sekarang: " + akar.jumlahPegawai()
                + " pegawai, " + formatRupiah(akar.totalGaji()) + ".");
    }

    // ---------- Dialog bantu ----------

    /** Input satu baris; null kalau pengguna menekan Batal / mengosongkan. */
    private String tanya(String judul, String pesan) {
        String jawab = JOptionPane.showInputDialog(this, pesan, judul,
                JOptionPane.QUESTION_MESSAGE);
        if (jawab == null || jawab.isBlank()) {
            return null;
        }
        return jawab.trim();
    }

    private void galat(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Gagal",
                JOptionPane.ERROR_MESSAGE);
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Berhasil",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /** Cari simpul (BFS); null + dialog kalau tidak ditemukan. */
    private KomponenOrganisasi cariSimpulAtauPesan(String nama) {
        KomponenOrganisasi hasil = akar.cari(nama);
        if (hasil == null) {
            galat("Tidak ditemukan: '" + nama + "'.");
        }
        return hasil;
    }

    /** Cari unit; null + dialog kalau tidak ditemukan atau bukan unit. */
    private UnitOrganisasi cariUnitAtauPesan(String nama) {
        KomponenOrganisasi hasil = cariSimpulAtauPesan(nama);
        if (hasil == null) {
            return null;
        }
        if (hasil.getClass() != UnitOrganisasi.class) {
            galat("'" + nama + "' bukan unit (jenisnya "
                    + hasil.getClass().getSimpleName() + ").");
            return null;
        }
        return (UnitOrganisasi) hasil; // aman: sudah dicek getClass() di atas
    }

    /** Membaca angka; menolak bukan angka / negatif dengan dialog. */
    private Double bacaAngka(String teks, String keterangan) {
        double nilai;
        try {
            nilai = Double.parseDouble(teks.trim());
        } catch (NumberFormatException e) {
            galat(keterangan + " harus berupa angka.");
            return null;
        }
        if (nilai < 0) {
            galat(keterangan + " tidak boleh negatif.");
            return null;
        }
        return nilai;
    }

    // ---------- 5 operasi + cari ----------

    private void tambahUnit() {
        String namaInduk = tanya("Tambah Unit", "Nama induk (unit):");
        if (namaInduk == null) {
            return;
        }
        UnitOrganisasi induk = cariUnitAtauPesan(namaInduk);
        if (induk == null) {
            return;
        }
        String nama = tanya("Tambah Unit", "Nama unit baru:");
        if (nama == null) {
            return;
        }
        try {
            induk.tambah(new UnitOrganisasi(nama));
            segarkan();
            info("Unit '" + nama + "' ditambahkan di bawah '"
                    + induk.getNama() + "'.");
        } catch (IllegalArgumentException e) {
            galat("Gagal: " + e.getMessage());
        }
    }

    private void tambahPegawai() {
        JComboBox<String> pilihJenis = new JComboBox<>(
                new String[]{"Dosen", "Staf"});
        JTextField isiNama = new JTextField(20);
        JTextField isiJabatan = new JTextField(20);
        JTextField isiGajiPokok = new JTextField(12);
        JTextField isiTunjangan = new JTextField(12);
        JTextField isiInduk = new JTextField(20);
        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("Jenis pegawai:"));
        panel.add(pilihJenis);
        panel.add(new JLabel("Nama pegawai:"));
        panel.add(isiNama);
        panel.add(new JLabel("Jabatan / golongan:"));
        panel.add(isiJabatan);
        panel.add(new JLabel("Gaji pokok (angka):"));
        panel.add(isiGajiPokok);
        panel.add(new JLabel("Tunjangan (angka):"));
        panel.add(isiTunjangan);
        panel.add(new JLabel("Nama induk (unit):"));
        panel.add(isiInduk);
        int jawab = JOptionPane.showConfirmDialog(this, panel,
                "Tambah Pegawai", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (jawab != JOptionPane.OK_OPTION) {
            return;
        }
        String nama = isiNama.getText().trim();
        String jabatan = isiJabatan.getText().trim();
        if (nama.isEmpty() || jabatan.isEmpty()) {
            galat("Nama pegawai dan jabatan/golongan tidak boleh kosong.");
            return;
        }
        Double gajiPokok = bacaAngka(isiGajiPokok.getText(), "Gaji pokok");
        if (gajiPokok == null) {
            return;
        }
        Double tunjangan = bacaAngka(isiTunjangan.getText(), "Tunjangan");
        if (tunjangan == null) {
            return;
        }
        String namaInduk = isiInduk.getText().trim();
        if (namaInduk.isEmpty()) {
            galat("Nama induk tidak boleh kosong.");
            return;
        }
        UnitOrganisasi induk = cariUnitAtauPesan(namaInduk);
        if (induk == null) {
            return;
        }
        try {
            KomponenOrganisasi pegawai;
            if (pilihJenis.getSelectedItem().equals("Dosen")) {
                pegawai = new Dosen(nama, jabatan, gajiPokok, tunjangan);
            } else {
                pegawai = new Staf(nama, jabatan, gajiPokok, tunjangan);
            }
            induk.tambah(pegawai);
            segarkan();
            info("Pegawai '" + nama + "' ditambahkan di bawah '"
                    + induk.getNama() + "'.");
        } catch (IllegalArgumentException e) {
            galat("Gagal: " + e.getMessage());
        }
    }

    private void hapusSimpul() {
        String nama = tanya("Hapus Simpul", "Nama simpul yang dihapus:");
        if (nama == null) {
            return;
        }
        KomponenOrganisasi simpul = cariSimpulAtauPesan(nama);
        if (simpul == null) {
            return;
        }
        if (simpul.getInduk() == null) {
            galat("Gagal: root '" + simpul.getNama()
                    + "' tidak boleh dihapus.");
            return;
        }
        try {
            UnitOrganisasi induk = simpul.getInduk();
            induk.hapus(simpul);
            segarkan();
            info("Simpul '" + simpul.getNama() + "' dihapus dari '"
                    + induk.getNama() + "'.");
        } catch (IllegalArgumentException e) {
            galat("Gagal: " + e.getMessage());
        }
    }

    private void pindahSimpul() {
        String nama = tanya("Pindah Simpul", "Nama simpul yang dipindah:");
        if (nama == null) {
            return;
        }
        KomponenOrganisasi simpul = cariSimpulAtauPesan(nama);
        if (simpul == null) {
            return;
        }
        if (simpul.getInduk() == null) {
            galat("Gagal: root '" + simpul.getNama()
                    + "' tidak dapat dipindah.");
            return;
        }
        String namaInduk = tanya("Pindah Simpul", "Nama induk baru (unit):");
        if (namaInduk == null) {
            return;
        }
        UnitOrganisasi indukBaru = cariUnitAtauPesan(namaInduk);
        if (indukBaru == null) {
            return;
        }
        try {
            simpul.pindahKe(indukBaru);
            segarkan();
            info("Simpul '" + simpul.getNama() + "' dipindah ke '"
                    + indukBaru.getNama() + "'.");
        } catch (IllegalArgumentException e) {
            galat("Gagal: " + e.getMessage());
        }
    }

    private void gabungkanUnit() {
        String namaSumber = tanya("Gabungkan Unit",
                "Nama unit sumber (yang digabungkan):");
        if (namaSumber == null) {
            return;
        }
        UnitOrganisasi sumber = cariUnitAtauPesan(namaSumber);
        if (sumber == null) {
            return;
        }
        String namaTujuan = tanya("Gabungkan Unit", "Nama unit tujuan:");
        if (namaTujuan == null) {
            return;
        }
        UnitOrganisasi tujuan = cariUnitAtauPesan(namaTujuan);
        if (tujuan == null) {
            return;
        }
        try {
            tujuan.gabungkan(sumber);
            segarkan();
            info("Unit '" + sumber.getNama() + "' digabungkan ke '"
                    + tujuan.getNama() + "'.");
        } catch (IllegalArgumentException e) {
            galat("Gagal: " + e.getMessage());
        }
    }

    private void pecahUnit() {
        String namaUnit = tanya("Pecah Unit", "Nama unit yang dipecah:");
        if (namaUnit == null) {
            return;
        }
        UnitOrganisasi unit = cariUnitAtauPesan(namaUnit);
        if (unit == null) {
            return;
        }
        String namaBaru = tanya("Pecah Unit", "Nama unit baru:");
        if (namaBaru == null) {
            return;
        }
        String daftar = tanya("Pecah Unit",
                "Nama anak yang dipindah, dipisah titik koma (;):");
        if (daftar == null) {
            return;
        }
        // Kumpulkan & validasi SEMUA anak dulu sebelum memanggil pecah(),
        // supaya pohon tidak tertinggal setengah berubah kalau ada yang salah.
        List<KomponenOrganisasi> anakDipindah = new ArrayList<>();
        for (String potong : daftar.split(";", -1)) {
            String namaAnak = potong.trim();
            if (namaAnak.isEmpty()) {
                continue;
            }
            KomponenOrganisasi anak = akar.cari(namaAnak);
            if (anak == null) {
                galat("Tidak ditemukan: '" + namaAnak + "'.");
                return;
            }
            anakDipindah.add(anak);
        }
        if (anakDipindah.isEmpty()) {
            galat("Tidak ada anak yang dipilih untuk dipindah.");
            return;
        }
        try {
            UnitOrganisasi baru = unit.pecah(namaBaru, anakDipindah);
            segarkan();
            info("Unit '" + unit.getNama() + "' dipecah; unit baru '"
                    + baru.getNama() + "' berisi " + baru.jumlahPegawai()
                    + " pegawai.");
        } catch (IllegalArgumentException e) {
            galat("Gagal: " + e.getMessage());
        }
    }

    private void cariSimpul() {
        String nama = tanya("Cari Simpul (BFS)", "Nama simpul yang dicari:");
        if (nama == null) {
            return;
        }
        KomponenOrganisasi hasil = akar.cari(nama);
        if (hasil == null) {
            galat("Tidak ditemukan: '" + nama + "'.");
            return;
        }
        String induk = hasil.getInduk() == null
                ? "-" : hasil.getInduk().getNama();
        info("Ditemukan: '" + hasil.getNama() + "'\n"
                + "Jenis: " + hasil.getClass().getSimpleName() + "\n"
                + "Induk: " + induk + "\n"
                + "Total gaji: " + formatRupiah(hasil.totalGaji()) + "\n"
                + "Jumlah pegawai: " + hasil.jumlahPegawai());
    }

    // ---------- Simpan / muat / reset ----------

    private void simpan() {
        JFileChooser pilih = new JFileChooser();
        pilih.setSelectedFile(new File("struktur_k3.txt"));
        if (pilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            PenyimpananStruktur.simpan(akar,
                    pilih.getSelectedFile().getAbsolutePath());
            info("Struktur disimpan ke '"
                    + pilih.getSelectedFile().getName() + "'.");
        } catch (IOException | IllegalArgumentException e) {
            galat("Gagal menyimpan: " + e.getMessage());
        }
    }

    private void muat() {
        JFileChooser pilih = new JFileChooser();
        if (pilih.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            akar = PenyimpananStruktur.muat(
                    pilih.getSelectedFile().getAbsolutePath());
            segarkan();
            info("Struktur dimuat dari '"
                    + pilih.getSelectedFile().getName() + "'.");
        } catch (IOException | IllegalArgumentException e) {
            galat("Gagal memuat: " + e.getMessage());
        }
    }

    private void reset() {
        int jawab = JOptionPane.showConfirmDialog(this,
                "Muat ulang data awal (25 simpul, 11 unit + 14 pegawai)?\n"
                + "Semua perubahan sejak data awal akan hilang.",
                "Reset Data Awal", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        akar = DataAwal.bangunStrukturAwal();
        segarkan();
        info("Data awal dimuat ulang (25 simpul, 11 unit + 14 pegawai).");
    }

    // ---------- Util ----------

    /** "Rp72.700.000" — titik sebagai pemisah ribuan. */
    private static String formatRupiah(double angka) {
        return "Rp" + String.format(Locale.US, "%,.0f", angka)
                .replace(',', '.');
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuiK3().setVisible(true));
    }
}
