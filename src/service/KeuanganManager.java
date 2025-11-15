package service;

import java.util.ArrayList;
import java.util.List;
import model.Transaksi;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalTime;

/**
 *
 * @author SYARIF
 */
public class KeuanganManager {

    private final List<Transaksi> data = new ArrayList<>();
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");

    // Method yang dicari KeuanganFrame
    public String formatTanggal(Date date) {
        if (date == null) {
            return "";
        }
        return sdf.format(date);
    }
    // ===== CRUD di list =====

    public void tambahTransaksi(Transaksi t) {
        data.add(t);
    }

    public void ubahTransaksi(int index, Transaksi baru) {
        if (index >= 0 && index < data.size()) {
            data.set(index, baru);
        }
    }

    public void hapusTransaksi(int index) {
        if (index >= 0 && index < data.size()) {
            data.remove(index);
        }
    }

    public List<Transaksi> getSemuaTransaksi() {
        return new ArrayList<>(data); // kembalikan copy supaya aman
    }

    // ===== Perhitungan statistik =====

    public double getTotalPemasukan() {
        double total = 0.0;
        for (Transaksi t : data) {
            if ("Pemasukan".equalsIgnoreCase(t.getKategori())) {
                total += t.getJumlah();
            }
        }
        return total;
    }

    public double getTotalPengeluaran() {
        double total = 0.0;
        for (Transaksi t : data) {
            if ("Pengeluaran".equalsIgnoreCase(t.getKategori())) {
                total += t.getJumlah();
            }
        }
        return total;
    }

    public double getSaldo() {
        return getTotalPemasukan() - getTotalPengeluaran();
    }

    // ===== Filter untuk combobox bawah =====

    public List<Transaksi> getTransaksiTerfilter(String filterJenis, String filterKategori) {
        List<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : data) {

            // filterJenis: "Semua", "Pemasukan", "Pengeluaran"
            if (!"Semua".equalsIgnoreCase(filterJenis)
                    && !t.getKategori().equalsIgnoreCase(filterJenis)) {
                continue;
            }

            // filterKategori: "Semua" atau salah satu item kategori detail
            if (!"Semua".equalsIgnoreCase(filterKategori)
                    && !t.getJenis().equalsIgnoreCase(filterKategori)) {
                continue;
            }

            hasil.add(t);
        }
        return hasil;
    }

 public void exportCsv(File file) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {

            // header
            bw.write("tanggal;jam;deskripsi;kategori;jenis;jumlah;memo");
            bw.newLine();

            for (Transaksi t : data) {
                String tanggalStr = t.getTanggal() != null ? sdf.format(t.getTanggal()) : "";
                String jamStr = t.getWaktu() != null ? t.getWaktu().toString() : "";

                String deskripsi = safe(t.getDeskripsi());
                String kategori = safe(t.getKategori());
                String jenis = safe(t.getJenis());
                String memo = safe(t.getMemo());
                String jumlah = Double.toString(t.getJumlah());

                String line = String.join(";", tanggalStr, jamStr,
                        deskripsi, kategori, jenis, jumlah, memo);
                bw.write(line);
                bw.newLine();
            }
        }
    }

    // supaya tidak ada ; atau newline yang mengacaukan CSV
    private String safe(String s) {
        if (s == null) return "";
        return s.replace(";", ",").replace("\n", " ").replace("\r", " ");
    }
        // ===== IMPORT DARI CSV =====
    public void importCsv(File file) throws IOException {
        List<Transaksi> baru = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean header = true;

            while ((line = br.readLine()) != null) {
                if (header) { // lewati baris header pertama
                    header = false;
                    continue;
                }

                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(";", -1);
                if (parts.length < 7) continue;

                Date tanggal = null;
                LocalTime waktu = null;
                try {
                    if (!parts[0].isEmpty()) {
                        tanggal = sdf.parse(parts[0]);
                    }
                    if (!parts[1].isEmpty()) {
                        waktu = LocalTime.parse(parts[1]);
                    }
                } catch (ParseException e) {
                    // kalau format salah, lewati baris ini
                    continue;
                }

                String deskripsi = parts[2];
                String kategori = parts[3];
                String jenis = parts[4];
                double jumlah = 0;
                if (!parts[5].isEmpty()) {
                    try {
                        jumlah = Double.parseDouble(parts[5]);
                    } catch (NumberFormatException ignored) {}
                }
                String memo = parts[6];

                Transaksi t = new Transaksi(tanggal, waktu, deskripsi,
                        kategori, jenis, jumlah, memo);
                baru.add(t);
            }
        }

        // ganti data lama dengan data baru
        data.clear();
        data.addAll(baru);
    }
      public void updateTransaksi(Transaksi lama, Transaksi baru) {
        int idx = data.indexOf(lama);
        if (idx != -1) {
            data.set(idx, baru);
        }
    }

    public void hapusTransaksi(Transaksi t) {
        data.remove(t);
    }
}