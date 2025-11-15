package model;
import java.util.Date;
import java.time.LocalTime;
/**
 *
 * @author SYARIF
 */
public class Transaksi {

    private Date tanggal;
    private LocalTime waktu;
    private String deskripsi;
    // cmbKategori: "Pemasukan" / "Pengeluaran"
    private String kategori;
    // cmbJenis: "Makan & Minum", dst
    private String jenis;
    private double jumlah;
    private String memo;

    // konstruktor kosong
    public Transaksi() {
    }

    // konstruktor lengkap (ini yang dipakai di KeuanganFrame)
    public Transaksi(Date tanggal, LocalTime waktu,
                     String deskripsi, String kategori,
                     String jenis, double jumlah, String memo) {
        this.tanggal = tanggal;
        this.waktu = waktu;
        this.deskripsi = deskripsi;
        this.kategori = kategori;
        this.jenis = jenis;
        this.jumlah = jumlah;
        this.memo = memo;
    }

    // ===== Getter & Setter =====
    public Date getTanggal() {
        return tanggal;
    }

    public void setTanggal(Date tanggal) {
        this.tanggal = tanggal;
    }

    public LocalTime getWaktu() {
        return waktu;
    }

    public void setWaktu(LocalTime waktu) {
        this.waktu = waktu;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public double getJumlah() {
        return jumlah;
    }

    public void setJumlah(double jumlah) {
        this.jumlah = jumlah;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    // 👉 Tambahan khusus untuk KeuanganFrame
    public int getJam() {
        return (waktu != null) ? waktu.getHour() : 0;
    }

    public int getMenit() {
        return (waktu != null) ? waktu.getMinute() : 0;
    }
}