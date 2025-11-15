# Aplikasi Keuangan Pribadi

Aplikasi desktop sederhana berbasis **Java Swing** untuk mencatat dan memantau **keuangan pribadi**.  
Pengguna dapat menambahkan pemasukan/pengeluaran, mengubah dan menghapus transaksi, melihat statistik,
serta melakukan **import / export data ke CSV**. Tampilan menggunakan **tema biru** agar lebih nyaman dilihat.

---
<img width="845" height="947" alt="image" src="https://github.com/user-attachments/assets/0931d215-40d1-4b33-ac3b-969665b27b40" />

## ✨ Fitur Utama

### 1. Pencatatan Transaksi

- Tanggal menggunakan `JDateChooser`
- Jam & menit menggunakan `JSpinField`
- Input:
  - **Jumlah Rp**
  - **Deskripsi**
  - **Jenis** (Pemasukan / Pengeluaran)
  - **Kategori** (dinamis sesuai jenis)
  - **Memo** (catatan tambahan)

### 2. Jenis & Kategori Dinamis

- Jika **Jenis = Pemasukan** → kategori:
  - `Gaji`, `Bonus`, `Penjualan`, `Hadiah`, `Lainnya`
- Jika **Jenis = Pengeluaran** → kategori:
  - `Makan & Minum`, `Transportasi`, `Belanja Harian`,
  - `Tagihan & Utilitas`, `Pendidikan`, `Kesehatan`,
  - `Hiburan & Rekreasi`, `Pulsa & Data`, `Hadiah & Donasi`, `Lainnya`

### 3. Manajemen Data (CRUD)

- **Tambah** transaksi baru
- **Ubah** transaksi yang dipilih di tabel
- **Hapus** transaksi yang dipilih di tabel
- **Bersih** untuk mengosongkan form input

### 4. Statistik Otomatis

- Total Pemasukan
- Total Pengeluaran
- Saldo = Pemasukan − Pengeluaran  
Statistik akan mengikuti data yang sedang tampil di tabel (setelah filter).

### 5. Filter Data

- Filter **Jenis**: Semua / Pemasukan / Pengeluaran
- Filter **Kategori**: Semua / kategori tertentu
- Tombol **Terapkan Filter** untuk menyaring data di tabel.

### 6. Import & Export CSV

- **Export CSV**: menyimpan semua transaksi ke file `.csv`
- **Import CSV**: memuat transaksi dari file `.csv`
- Memudahkan backup dan pemindahan data.

---

## 🧩 Teknologi yang Digunakan

- **Java SE** (JDK 8+ / 17)
- **Java Swing** untuk antarmuka
- **NetBeans IDE** (project Ant)
- Library:
  - `com.toedter.calendar.JDateChooser`
  - `com.toedter.components.JSpinField`

---

## 🗂 Struktur Proyek

```text
AplikasiKeuanganPribadi
└── src
    ├── model
    │   └── Transaksi.java
    ├── service
    │   └── KeuanganManager.java
    └── ui
        └── KeuanganFrame.java
``` 
### 📁 Struktur Proyek

- `model/Transaksi.java`  
  Menyimpan data transaksi: tanggal, waktu (`LocalTime`), deskripsi, jenis, kategori, jumlah, memo.

- `service/KeuanganManager.java`  
  Mengelola list transaksi di memori, CRUD transaksi, perhitungan total, serta import/export CSV.

- `ui/KeuanganFrame.java`  
  JFrame utama: mengatur tampilan form, tabel, statistik, filter, dan event tombol.


## 🚀 Cara Menjalankan

1. Buka project di **NetBeans**  
   `File → Open Project…` lalu pilih folder `AplikasiKeuanganPribadi`.
2. Pastikan library **JCalendar** (berisi `JDateChooser` dan `JSpinField`) sudah ditambahkan di **Libraries**.
3. Klik kanan project → **Clean and Build**.
4. Klik kanan lagi project → **Run**  
   atau jalankan langsung class `ui.KeuanganFrame`.

---

## 📌 Cara Menggunakan

### 1. Menambah Transaksi

1. Pilih **tanggal**, atur **jam & menit**.
2. Isi **Jumlah Rp**, **Deskripsi**, dan **Memo** (opsional).
3. Pilih **Jenis** (Pemasukan / Pengeluaran).  
   Kategori akan otomatis mengikuti jenis.
4. Pilih **Kategori** yang sesuai.
5. Klik tombol **Tambah**.  
   Transaksi akan muncul di tabel dan statistik otomatis ter-update.

### 2. Mengubah Transaksi

1. Klik salah satu baris transaksi di tabel.
2. Data transaksi akan muncul di form bagian atas.
3. Ubah nilai yang diinginkan (tanggal, jumlah, deskripsi, jenis, kategori, memo).
4. Klik tombol **Ubah**.  
   Data di tabel dan statistik akan ikut diperbarui.

### 3. Menghapus Transaksi

1. Pilih baris transaksi di tabel.
2. Klik tombol **Hapus**.
3. Klik **Yes** pada dialog konfirmasi apabila benar-benar ingin menghapus.
4. Tabel dan statistik akan otomatis disegarkan.

### 4. Menggunakan Filter

1. Atur **Filter Jenis** (Semua / Pemasukan / Pengeluaran).
2. Atur **Filter Kategori** (Semua / Gaji / Makan & Minum / dll).
3. Klik tombol **Terapkan Filter**.
4. Tabel hanya menampilkan transaksi yang sesuai filter, dan statistik menyesuaikan.

### 5. Import / Export CSV

- **Export CSV**
  1. Klik tombol **Export**.
  2. Pilih folder tujuan dan beri nama file (misal: `keuangan.csv`).
  3. Klik **Save** → semua transaksi akan disimpan ke file CSV.

- **Import CSV**
  1. Klik tombol **Import**.
  2. Pilih file CSV yang pernah di-export sebelumnya.
  3. Klik **Open** → data dari file akan dimuat ke tabel dan statistik.

## 🎨 Desain & Tema

**Tema utama:** Biru

- Judul **Memo** dan **statistik** menggunakan warna biru.
- Tombol penting seperti **Tambah**, **Export**, dan **Terapkan Filter** diberi warna biru.
- Tombol **Hapus** menggunakan warna merah agar jelas sebagai aksi penghapusan.

**Tabel:**

- Header tabel diberi warna biru muda.
- Kolom **Jumlah** diratakan ke kanan seperti laporan keuangan.

---

## 📌 Status

Project ini dibuat sebagai tugas **Ujian Tengah Semester (UTS) Praktikum PBO 2**  
oleh **Muhammad Syarif Riduan – 2310010459**.
