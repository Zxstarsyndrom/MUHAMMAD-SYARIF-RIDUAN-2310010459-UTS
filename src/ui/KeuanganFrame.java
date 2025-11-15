package ui;
import model.Transaksi;
import service.KeuanganManager;
import java.util.Date;
import java.time.LocalTime;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.io.IOException;
import javax.swing.JFileChooser;
import java.util.ArrayList;
import java.util.List;
import java.awt.Color;
import java.awt.Font;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
/**
 *
 * @author SYARIF
 */
public class KeuanganFrame extends javax.swing.JFrame {
    private final KeuanganManager manager = new KeuanganManager();
    private final List<Transaksi> daftarTampil = new ArrayList<>();
    // Kategori khusus untuk PEMASUKAN dan PENGELUARAN
    private static final String[] KATEGORI_PEMASUKAN = {
        "Gaji",
        "Bonus",
        "Penjualan",
        "Hadiah",
        "Lainnya"
    };

    private static final String[] KATEGORI_PENGELUARAN = {
        "Makan & Minum",
        "Transportasi",
        "Belanja Harian",
        "Tagihan & Utilitas",
        "Pendidikan",
        "Kesehatan",
        "Hiburan & Rekreasi",
        "Pulsa & Data",
        "Hadiah & Donasi",
        "Lainnya"
    };
    private static final String DEFAULT_DATA_FILE = "data_keuangan.csv";
    private final File dataFile = new File(DEFAULT_DATA_FILE);
    private static final Color COLOR_BG_MAIN   = new Color(245, 245, 245); // abu muda
    private static final Color COLOR_PANEL     = Color.WHITE;              // panel putih
    private static final Color COLOR_PRIMARY   = new Color(25, 118, 210);  // biru utama (#1976D2)
    private static final Color COLOR_PRIMARY_SOFT = new Color(227, 242, 253); // biru sangat muda
    private static final Color COLOR_DANGER    = new Color(211, 47, 47);   // merah untuk Hapus

    /**
     * Creates new form KeuanganFrame
     */
    public KeuanganFrame() {
        initComponents();
        setLocationRelativeTo(null); 
        initForm();
        initListeners();
        muatDataAwal();
        applyThemeBiru(); 
    }
    private void initForm() {
        // tanggal & jam default = sekarang
        dateChooserTanggal.setDate(new Date());

        spinJam.setMinimum(0);
        spinJam.setMaximum(23);
        spinMenit.setMinimum(0);
        spinMenit.setMaximum(59);

        LocalTime now = LocalTime.now();
        spinJam.setValue(now.getHour());
        spinMenit.setValue(now.getMinute());
        // Jenis hanya 2: Pemasukan / Pengeluaran
        cmbJenis.removeAllItems();
        cmbJenis.addItem("Pemasukan");
        cmbJenis.addItem("Pengeluaran");

        // Isi kategori awal sesuai jenis yang dipilih
        updateKategoriCombo();

        // kosongkan input
        jTextField1.setText(""); // deskripsi
        txtJumlah.setText("");
        txtMemo.setText("");

            // ==== FILTER BAWAH ====
        // isi Filter Jenis
        cmbFilterJenis.removeAllItems();
        cmbFilterJenis.addItem("Semua");
        cmbFilterJenis.addItem("Pemasukan");
        cmbFilterJenis.addItem("Pengeluaran");
        cmbFilterJenis.setSelectedIndex(0);

        // isi Filter Kategori menyesuaikan filter jenis
        updateFilterKategoriCombo();

        // statistik awal
        lblTotalPemasukan.setText("Rp 0");
        lblTotalPengeluaran.setText("Rp 0");
        lblSaldo.setText("Rp 0");
        
        jLabel7.setFont(jLabel7.getFont().deriveFont(Font.BOLD, 18f)); // "statistik"
        jLabel8.setFont(jLabel8.getFont().deriveFont(Font.BOLD));      // Total Pemasukan
        jLabel9.setFont(jLabel9.getFont().deriveFont(Font.BOLD));      // Total Pengeluaran
        jLabel10.setFont(jLabel10.getFont().deriveFont(Font.BOLD));    // Saldo
        // kosongkan tabel (awal aplikasi)
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
    }
private void initListeners() {
    btnTambah.addActionListener(e -> tambahTransaksi());
    btnBersih.addActionListener(e -> bersihForm());
    btnFilter.addActionListener(e -> refreshTabel());

    btnUbah.addActionListener(e -> ubahTransaksi());
    btnHapus.addActionListener(e -> hapusTransaksi());

    btnExport.addActionListener(e -> doExport());
    btnImport.addActionListener(e -> doImport());
    cmbJenis.addActionListener(e -> updateKategoriCombo());
        // ubah pilihan filter jenis → update kategori & refresh tabel
    cmbFilterJenis.addActionListener(e -> {
        updateFilterKategoriCombo();
        refreshTabel();    // optional: langsung refresh saat filter berubah
    });

    // kalau mau filter langsung jalan saat pilih kategori:
    cmbFilterKategori.addActionListener(e -> refreshTabel());


        // klik baris tabel -> isi kembali ke form
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
    }
private void updateKategoriCombo() {
    String jenisDipilih = (String) cmbJenis.getSelectedItem();
    cmbKategori.removeAllItems();

    if ("Pemasukan".equalsIgnoreCase(jenisDipilih)) {
        for (String k : KATEGORI_PEMASUKAN) {
            cmbKategori.addItem(k);
        }
    } else if ("Pengeluaran".equalsIgnoreCase(jenisDipilih)) {
        for (String k : KATEGORI_PENGELUARAN) {
            cmbKategori.addItem(k);
        }
    }
}
private void updateFilterKategoriCombo() {
    String filterJenis = (String) cmbFilterJenis.getSelectedItem();
    cmbFilterKategori.removeAllItems();

    // selalu punya "Semua" di paling atas
    cmbFilterKategori.addItem("Semua");

    if ("Pemasukan".equalsIgnoreCase(filterJenis)) {
        for (String k : KATEGORI_PEMASUKAN) {
            cmbFilterKategori.addItem(k);
        }
    } else if ("Pengeluaran".equalsIgnoreCase(filterJenis)) {
        for (String k : KATEGORI_PENGELUARAN) {
            cmbFilterKategori.addItem(k);
        }
    } else {
        // filterJenis = "Semua" → tampilkan gabungan semua kategori
        for (String k : KATEGORI_PEMASUKAN) {
            cmbFilterKategori.addItem(k);
        }
        for (String k : KATEGORI_PENGELUARAN) {
            cmbFilterKategori.addItem(k);
        }
    }

    cmbFilterKategori.setSelectedIndex(0); // balik ke "Semua"
}


    // Tambah transaksi baru
    private void tambahTransaksi() {
    try {
        // 1. Ambil tanggal
        Date tanggal = dateChooserTanggal.getDate();
        if (tanggal == null) {
            JOptionPane.showMessageDialog(this, "Tanggal belum dipilih");
            return;
        }

        // 2. Ambil jam & menit
        int jam = spinJam.getValue();
        int menit = spinMenit.getValue();
        LocalTime waktu = LocalTime.of(jam, menit);

        // 3. Ambil teks lain
        String deskripsi = jTextField1.getText().trim();
        String jenis = (String) cmbJenis.getSelectedItem();       // Pemasukan / Pengeluaran
        String kategori = (String) cmbKategori.getSelectedItem(); // Kategori detail

        String memo = txtMemo.getText().trim();

        // 4. Ambil & bersihkan angka jumlah
        String teksJumlah = txtJumlah.getText().trim();
        if (teksJumlah.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Jumlah belum diisi");
            return;
        }

        // buang Rp, spasi, dan titik pemisah ribuan
        teksJumlah = teksJumlah.replace("Rp", "")
                               .replace("rp", "")
                               .replace(".", "")
                               .replace(" ", "");

        // ganti koma jadi titik untuk desimal
        teksJumlah = teksJumlah.replace(",", ".");

        // debug (boleh dihapus nanti)
        System.out.println("Debug jumlah = '" + teksJumlah + "'");

        // parse ke double
        double jumlah = Double.parseDouble(teksJumlah);

       // 5. Buat objek transaksi
        Transaksi t = new Transaksi(tanggal, waktu, deskripsi,
                            kategori, jenis, jumlah, memo);

        // 6. Simpan via manager
        manager.tambahTransaksi(t);

        JOptionPane.showMessageDialog(this, "Transaksi berhasil ditambahkan");

        // 7. Refresh tabel + statistik + bersihkan form
        refreshTabel();   // isi ulang jTable1 dari daftar transaksi di manager
        bersihForm();     // reset input atas
        simpanOtomatis(); // ⬅️ simpan ke file

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this,
                "Jumlah harus berupa angka",
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}


    // Bersihkan input saja (tabel & data tidak dihapus)
    private void bersihForm() {
        dateChooserTanggal.setDate(new Date());
        LocalTime now = LocalTime.now();
        spinJam.setValue(now.getHour());
        spinMenit.setValue(now.getMinute());

        jTextField1.setText("");
        txtJumlah.setText("");
        txtMemo.setText("");
        cmbKategori.setSelectedIndex(0);
        cmbJenis.setSelectedIndex(0);

        jTable1.clearSelection();
    }

    // Refresh isi tabel dari data manager + terapkan filter
    private void refreshTabel() {
    DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
    model.setRowCount(0);

    // kosongkan daftar transaksi yang sedang tampil
    daftarTampil.clear();

    String filterJenis = (String) cmbFilterJenis.getSelectedItem();      // Semua/Pemasukan/Pengeluaran
    String filterKategori = (String) cmbFilterKategori.getSelectedItem(); // Semua / Makan & Minum / dst

    for (Transaksi t : manager.getSemuaTransaksi()) {
        boolean cocok = true;

        if (filterJenis != null && !"Semua".equals(filterJenis)) {
            if (!filterJenis.equalsIgnoreCase(t.getJenis())) {
                cocok = false;
            }
        }

        if (filterKategori != null && !"Semua".equals(filterKategori)) {
            if (!filterKategori.equalsIgnoreCase(t.getKategori())) {
                cocok = false;
            }
        }

        if (!cocok) continue;

        // simpan objek yang ditampilkan, biar bisa diubah/hapus
        daftarTampil.add(t);

        Object[] rowData = {
            manager.formatTanggal(t.getTanggal()),
            String.format("%02d:%02d", t.getWaktu().getHour(), t.getWaktu().getMinute()),
            t.getDeskripsi(),
            t.getKategori(),  // Kategori detail
            t.getJenis(),     // Pemasukan / Pengeluaran
            t.getJumlah(),
            t.getMemo()
        };
        model.addRow(rowData);
    }

    hitungStatistik();
}


    // Hitung total pemasukan, pengeluaran, saldo
    private void hitungStatistik() {
        double totalMasuk = 0;
        double totalKeluar = 0;

        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            String jenis = (String) model.getValueAt(i, 4); // kolom Jenis (Pemasukan/Pengeluaran)
            Object val = model.getValueAt(i, 5);             // kolom Jumlah

            double jumlah = 0;
            if (val instanceof Number) {
                jumlah = ((Number) val).doubleValue();
            } else if (val != null) {
                try {
                    jumlah = Double.parseDouble(val.toString());
                } catch (NumberFormatException ignore) {}
            }

            if ("Pemasukan".equalsIgnoreCase(jenis)) {
                totalMasuk += jumlah;
            } else if ("Pengeluaran".equalsIgnoreCase(jenis)) {
                totalKeluar += jumlah;
            }
        }

        double saldo = totalMasuk - totalKeluar;

        lblTotalPemasukan.setText(String.format("Rp %, .0f", totalMasuk).replace(",", ".").trim());
        lblTotalPengeluaran.setText(String.format("Rp %, .0f", totalKeluar).replace(",", ".").trim());
        lblSaldo.setText(String.format("Rp %, .0f", saldo).replace(",", ".").trim());
    }

    // Saat klik baris tabel, isi kembali ke form atas (kecuali tanggal/jam dulu)
    private void isiFormDariTabel() {
    int row = jTable1.getSelectedRow();
    if (row == -1) return;

    DefaultTableModel model = (DefaultTableModel) jTable1.getModel();

    jTextField1.setText((String) model.getValueAt(row, 2)); // deskripsi
    txtJumlah.setText(String.valueOf(model.getValueAt(row, 5)));
    txtMemo.setText((String) model.getValueAt(row, 6));

    // Set Jenis dulu (Pemasukan/Pengeluaran)
    Object jenis = model.getValueAt(row, 4);
    if (jenis != null) {
        cmbJenis.setSelectedItem(jenis.toString());
    }

    // Setelah jenis diset, kategori sudah di-refresh oleh updateKategoriCombo()
    Object kategori = model.getValueAt(row, 3);
    if (kategori != null) {
        cmbKategori.setSelectedItem(kategori.toString());
    }
}
    

    // sementara: stub untuk Ubah & Hapus
    private void ubahTransaksi() {
    int row = jTable1.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this,
                "Pilih dulu baris yang mau diubah di tabel.",
                "Info",
                JOptionPane.INFORMATION_MESSAGE);
        return;
    }

    // transaksi lama yang sedang dipilih (sesuai tabel & filter)
    Transaksi lama = daftarTampil.get(row);

    try {
        // Ambil data baru dari form (sama seperti tambahTransaksi)
        Date tanggal = dateChooserTanggal.getDate();
        if (tanggal == null) {
            JOptionPane.showMessageDialog(this, "Tanggal belum dipilih");
            return;
        }

        int jam = spinJam.getValue();
        int menit = spinMenit.getValue();
        LocalTime waktu = LocalTime.of(jam, menit);

        String deskripsi = jTextField1.getText().trim();
        String kategori = (String) cmbKategori.getSelectedItem();
        String jenis = (String) cmbJenis.getSelectedItem();
        String memo = txtMemo.getText().trim();

        String teksJumlah = txtJumlah.getText().trim();
        if (teksJumlah.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Jumlah belum diisi");
            return;
        }

        teksJumlah = teksJumlah.replace("Rp", "")
                               .replace("rp", "")
                               .replace(".", "")
                               .replace(" ", "")
                               .replace(",", ".");

        double jumlah = Double.parseDouble(teksJumlah);

        // buat objek transaksi baru (data hasil edit)
        Transaksi baru = new Transaksi(tanggal, waktu, deskripsi,
                                       kategori, jenis, jumlah, memo);

        // update di manager
        manager.updateTransaksi(lama, baru);

        JOptionPane.showMessageDialog(this, "Transaksi berhasil diubah");

        // refresh tampilan & form
        refreshTabel();
        bersihForm();
        simpanOtomatis(); // ⬅️ simpan ke file

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this,
                "Jumlah harus berupa angka",
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

    private void hapusTransaksi() {
    int row = jTable1.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this,
                "Pilih dulu baris yang mau dihapus di tabel.",
                "Info",
                JOptionPane.INFORMATION_MESSAGE);
        return;
    }

    int konfirmasi = JOptionPane.showConfirmDialog(this,
            "Yakin ingin menghapus transaksi ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION);

    if (konfirmasi != JOptionPane.YES_OPTION) {
        return;
    }

    Transaksi target = daftarTampil.get(row);

    manager.hapusTransaksi(target);

    JOptionPane.showMessageDialog(this, "Transaksi berhasil dihapus");

    refreshTabel();
    bersihForm();
    simpanOtomatis(); // ⬅️ simpan ke file
}
    private void doExport() {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            try {
                manager.exportCsv(file);
                JOptionPane.showMessageDialog(this,
                        "Export berhasil ke: " + file.getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal export: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void doImport() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            try {
                manager.importCsv(file);
                refreshTabel(); // isi ulang tabel + statistik
                simpanOtomatis(); // ⬅️ simpan juga ke file default
                JOptionPane.showMessageDialog(this,
                        "Import berhasil dari: " + file.getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal import: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    private void muatDataAwal() {
    if (dataFile.exists()) {
        try {
            manager.importCsv(dataFile);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data awal: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    // setelah data di manager terisi, tampilkan ke tabel
    refreshTabel();
}
private void simpanOtomatis() {
    try {
        manager.exportCsv(dataFile);
    } catch (IOException ex) {
        System.err.println("Gagal menyimpan otomatis: " + ex.getMessage());
        // kalau mau, bisa juga pakai JOptionPane
    }
}
    private void applyThemeBiru() {
        // Background utama frame
        getContentPane().setBackground(COLOR_BG_MAIN);

        // Panel-panel utama
        Atas.setBackground(COLOR_PANEL);
        Tengah.setBackground(COLOR_PANEL);
        Bawah.setBackground(COLOR_PANEL);

        // Judul-judul
        jLabel5.setForeground(COLOR_PRIMARY); // "Memo"
        jLabel7.setForeground(COLOR_PRIMARY); // "statistik"

        // Tombol utama (aksi penting)
        stylePrimaryButton(btnTambah);
        stylePrimaryButton(btnExport);
        stylePrimaryButton(btnFilter);

        // Tombol netral
        styleNeutralButton(btnBersih);
        styleNeutralButton(btnImport);
        styleNeutralButton(btnUbah);

        // Tombol hapus = merah
        styleDangerButton(btnHapus);

        // ========= TABEL: BIKIN LEBIH TERANG & JELAS =========
        jTable1.setBackground(Color.WHITE);                 // isi tabel putih
        jTable1.setForeground(Color.BLACK);                 // teks hitam
        jTable1.setGridColor(new Color(224, 224, 224));     // garis grid tipis
        jTable1.setRowHeight(24);                           // baris sedikit lebih tinggi
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        jTable1.getColumnModel().getColumn(5).setCellRenderer(rightRenderer); // kolom Jumlah

        // Header tabel biru tegas + bold
        var header = jTable1.getTableHeader();
        header.setBackground(COLOR_PRIMARY);
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD));

        // Warna seleksi baris (lebih biru, kontras)
        jTable1.setSelectionBackground(new Color(144, 202, 249)); // biru sedang
        jTable1.setSelectionForeground(Color.BLACK);              // teks tetap jelas
    }

    // ==== helper tombol ====
    private void stylePrimaryButton(javax.swing.JButton btn) {
        btn.setBackground(COLOR_PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
    }

    private void styleNeutralButton(javax.swing.JButton btn) {
        btn.setBackground(Color.LIGHT_GRAY);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
    }

    private void styleDangerButton(javax.swing.JButton btn) {
        btn.setBackground(COLOR_DANGER);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        Atas = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        dateChooserTanggal = new com.toedter.calendar.JDateChooser();
        spinJam = new com.toedter.components.JSpinField();
        spinMenit = new com.toedter.components.JSpinField();
        jTextField1 = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        cmbKategori = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        cmbJenis = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtMemo = new javax.swing.JTextArea();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txtJumlah = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBersih = new javax.swing.JButton();
        jLabel13 = new javax.swing.JLabel();
        Bawah = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        lblTotalPemasukan = new javax.swing.JLabel();
        lblTotalPengeluaran = new javax.swing.JLabel();
        lblSaldo = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        cmbFilterJenis = new javax.swing.JComboBox<>();
        jLabel12 = new javax.swing.JLabel();
        cmbFilterKategori = new javax.swing.JComboBox<>();
        btnFilter = new javax.swing.JButton();
        Tengah = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btnImport = new javax.swing.JButton();
        btnExport = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Aplikasi Keuangan Pribadi");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setText("tanggal");

        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setText("deskripsi");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("kategori");

        cmbKategori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbKategoriActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("jenis");

        cmbJenis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbJenisActionPerformed(evt);
            }
        });

        txtMemo.setColumns(20);
        txtMemo.setRows(5);
        jScrollPane1.setViewportView(txtMemo);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setText("Memo");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("Jumlah RP:");

        btnTambah.setText("Tambah");

        btnUbah.setText("Ubah");

        btnHapus.setText("Hapus");

        btnBersih.setText("Bersih");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel13.setText("Jam");

        javax.swing.GroupLayout AtasLayout = new javax.swing.GroupLayout(Atas);
        Atas.setLayout(AtasLayout);
        AtasLayout.setHorizontalGroup(
            AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AtasLayout.createSequentialGroup()
                .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AtasLayout.createSequentialGroup()
                        .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(AtasLayout.createSequentialGroup()
                                .addGap(67, 67, 67)
                                .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AtasLayout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel6)
                                .addGap(9, 9, 9)))
                        .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(AtasLayout.createSequentialGroup()
                                .addComponent(spinJam, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(spinMenit, javax.swing.GroupLayout.DEFAULT_SIZE, 73, Short.MAX_VALUE))
                            .addComponent(dateChooserTanggal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jTextField1)
                            .addComponent(cmbKategori, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtJumlah)
                            .addComponent(cmbJenis, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(AtasLayout.createSequentialGroup()
                                .addGap(152, 152, 152)
                                .addComponent(jLabel5))
                            .addGroup(AtasLayout.createSequentialGroup()
                                .addGap(29, 29, 29)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 309, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(AtasLayout.createSequentialGroup()
                        .addGap(309, 309, 309)
                        .addComponent(btnTambah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUbah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnBersih)))
                .addContainerGap(61, Short.MAX_VALUE))
        );
        AtasLayout.setVerticalGroup(
            AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AtasLayout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AtasLayout.createSequentialGroup()
                        .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(dateChooserTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(spinJam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(spinMenit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel13))
                        .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(AtasLayout.createSequentialGroup()
                                .addGap(46, 46, 46)
                                .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel2)
                                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(AtasLayout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel6))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(cmbJenis, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(AtasLayout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(AtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus)
                    .addComponent(btnBersih)
                    .addComponent(btnTambah))
                .addContainerGap(9, Short.MAX_VALUE))
        );

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setText("statistik");

        jLabel8.setText("Total Pemasukan");

        jLabel9.setText("Total Pengeluaran");

        jLabel10.setText("Saldo");

        lblTotalPemasukan.setText("Rp 0");

        lblTotalPengeluaran.setText("Rp 0");

        lblSaldo.setText("Rp 0");

        jLabel11.setText("Filter Kategori");

        cmbFilterJenis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterJenisActionPerformed(evt);
            }
        });

        jLabel12.setText("Filter Jenis");

        cmbFilterKategori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterKategoriActionPerformed(evt);
            }
        });

        btnFilter.setText("Terapkan Filter");

        javax.swing.GroupLayout BawahLayout = new javax.swing.GroupLayout(Bawah);
        Bawah.setLayout(BawahLayout);
        BawahLayout.setHorizontalGroup(
            BawahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BawahLayout.createSequentialGroup()
                .addGap(67, 67, 67)
                .addGroup(BawahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(BawahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(BawahLayout.createSequentialGroup()
                        .addGroup(BawahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblTotalPengeluaran, javax.swing.GroupLayout.DEFAULT_SIZE, 161, Short.MAX_VALUE)
                            .addComponent(lblTotalPemasukan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(57, 57, 57)
                        .addGroup(BawahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(BawahLayout.createSequentialGroup()
                                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbFilterJenis, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(BawahLayout.createSequentialGroup()
                                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbFilterKategori, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                    .addGroup(BawahLayout.createSequentialGroup()
                        .addComponent(lblSaldo, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnFilter)
                        .addGap(14, 14, 14)))
                .addGap(67, 67, 67))
            .addGroup(BawahLayout.createSequentialGroup()
                .addGap(99, 99, 99)
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        BawahLayout.setVerticalGroup(
            BawahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BawahLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(BawahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(lblTotalPemasukan)
                    .addComponent(cmbFilterJenis, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12))
                .addGap(18, 18, 18)
                .addGroup(BawahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(lblTotalPengeluaran)
                    .addComponent(jLabel11)
                    .addComponent(cmbFilterKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22)
                .addGroup(BawahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(BawahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblSaldo)
                        .addComponent(btnFilter))
                    .addComponent(jLabel10))
                .addContainerGap(35, Short.MAX_VALUE))
        );

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Tanggal", "Jam", "Deskripsi", "Kategori", "Jenis (Pemasukan/Pengeluaran)", "Jumlah", "Memo"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Double.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane2.setViewportView(jTable1);

        btnImport.setText("Import");

        btnExport.setText("Export");

        javax.swing.GroupLayout TengahLayout = new javax.swing.GroupLayout(Tengah);
        Tengah.setLayout(TengahLayout);
        TengahLayout.setHorizontalGroup(
            TengahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(TengahLayout.createSequentialGroup()
                .addGroup(TengahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(TengahLayout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 621, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, TengahLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btnImport)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnExport)))
                .addContainerGap(33, Short.MAX_VALUE))
        );
        TengahLayout.setVerticalGroup(
            TengahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(TengahLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(TengahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnImport)
                    .addComponent(btnExport)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(Tengah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(Atas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(Bawah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(Atas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Tengah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Bawah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void cmbFilterJenisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterJenisActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbFilterJenisActionPerformed

    private void cmbKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbKategoriActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbKategoriActionPerformed

    private void cmbJenisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbJenisActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbJenisActionPerformed

    private void cmbFilterKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterKategoriActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbFilterKategoriActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(KeuanganFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(KeuanganFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(KeuanganFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(KeuanganFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new KeuanganFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Atas;
    private javax.swing.JPanel Bawah;
    private javax.swing.JPanel Tengah;
    private javax.swing.JButton btnBersih;
    private javax.swing.JButton btnExport;
    private javax.swing.JButton btnFilter;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnImport;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<String> cmbFilterJenis;
    private javax.swing.JComboBox<String> cmbFilterKategori;
    private javax.swing.JComboBox<String> cmbJenis;
    private javax.swing.JComboBox<String> cmbKategori;
    private com.toedter.calendar.JDateChooser dateChooserTanggal;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JLabel lblSaldo;
    private javax.swing.JLabel lblTotalPemasukan;
    private javax.swing.JLabel lblTotalPengeluaran;
    private com.toedter.components.JSpinField spinJam;
    private com.toedter.components.JSpinField spinMenit;
    private javax.swing.JTextField txtJumlah;
    private javax.swing.JTextArea txtMemo;
    // End of variables declaration//GEN-END:variables
}
