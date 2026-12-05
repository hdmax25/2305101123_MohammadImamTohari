# DompetKu — Aplikasi Pencatat Keuangan Harian (SQLite & Room)

Project Modul 7 ini mengimplementasikan aplikasi Android **DompetKu** (pencatat transaksi keuangan harian) dengan dua versi arsitektur database lokal:
1. **Versi SQLite Manual** (folder utama `modul7/`, package `com.example.modul7`)
2. **Versi Room Persistence Library** (folder `modul7/SQLiteDemoRoom/`, package `com.example.modul7.room`)

---

## 1. Struktur Project

### A. Versi SQLite (`modul7/`)
```text
modul7/
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/example/modul7/
│   │   ├── MainActivity.kt              # UI, form input, ringkasan saldo, dialog edit/hapus
│   │   ├── adapter/
│   │   │   └── TransactionAdapter.kt    # Adapter RecyclerView + format Rupiah & warna hijau/merah
│   │   ├── db/
│   │   │   ├── MyDatabaseHelper.kt      # SQLiteOpenHelper (expense.db, tabel transactions)
│   │   │   └── TransactionDAO.kt        # CRUD dengan ContentValues & Cursor
│   │   └── model/
│   │       └── Transaction.kt           # Data class model transaksi
│   └── res/
│       ├── drawable/                    # Ikon vektor (wallet, income, expense, calendar, edit, delete)
│       ├── layout/
│       │   ├── activity_main.xml        # Ringkasan saldo, form input, RecyclerView (0dp, weight 1)
│       │   ├── item_transaction.xml     # Card item transaksi + tombol Edit & Hapus (layout_weight)
│       │   └── dialog_edit_transaction.xml # Form dialog edit transaksi
│       └── values/
│           ├── colors.xml               # Palet warna tema, hijau pemasukan, merah pengeluaran
│           ├── strings.xml              # Seluruh teks & array kategori
│           └── themes.xml               # Tema Material 3
├── PERBANDINGAN.md                      # Tabel perbandingan SQLite vs Room
└── README.md                            # Dokumentasi project & debugging
```

### B. Versi Room (`modul7/SQLiteDemoRoom/`)
Memiliki tampilan dan fitur yang **sama persis**, dengan penggantian layer database menjadi:
- `model/Transaction.kt`: Menggunakan `@Entity(tableName = "transactions")` dan `@PrimaryKey(autoGenerate = true)`
- `db/TransactionDao.kt`: Interface `@Dao` dengan anotasi `@Insert`, `@Query`, `@Update`, `@Delete`
- `db/AppDatabase.kt`: Abstract class `@Database` turunan `RoomDatabase` (singleton `expense.db`)
- `app/build.gradle.kts`: Menambahkan dependensi `room-runtime`, `room-ktx`, dan `ksp(room-compiler)`

---

## 2. Alur Kerja CRUD

1. **Create (Simpan Transaksi):**
   - Pengguna memilih tipe (**Pemasukan** atau **Pengeluaran**), mengisi judul, nominal, kategori, dan tanggal (via `DatePickerDialog`).
   - Klik **Simpan Transaksi** -> validasi input (judul tidak boleh kosong, nominal > 0, kategori & tanggal terisi).
   - Data dimasukkan ke tabel `transactions` pada `expense.db` (melalui `TransactionDAO.insertTransaction()` di SQLite atau `TransactionDao.insertTransaction()` di Room).
   - Form dibersihkan, daftar `RecyclerView` dan ringkasan **Total Saldo / Pemasukan / Pengeluaran** langsung diperbarui, lalu muncul `Toast`.

2. **Read (Tampilkan Daftar & Ringkasan):**
   - Saat aplikasi dibuka (`onCreate`) atau setelah setiap perubahan data, `loadTransactions()` mengambil seluruh baris dari tabel `transactions` (`ORDER BY id DESC`).
   - Pada versi SQLite, `Cursor` dibaca dan wajib ditutup (`cursor.use { ... }`).
   - `TransactionAdapter.updateData()` memperbarui list dan memanggil `notifyDataSetChanged()`.
   - Ringkasan menghitung total pemasukan (hijau), total pengeluaran (merah), dan total saldo (`pemasukan - pengeluaran`).

3. **Update (Edit Transaksi):**
   - Klik tombol **Edit** pada item `RecyclerView` -> memanggil `showEditDialog(transaction)`.
   - `AlertDialog` menampilkan form yang sudah terisi data transaksi saat itu.
   - Setelah validasi dan klik **Simpan Perubahan**, database diperbarui (`whereClause = "id=?"` pada SQLite, `@Update` pada Room), lalu daftar dan saldo diperbarui.

4. **Delete (Hapus Transaksi):**
   - Klik tombol **Hapus** pada item `RecyclerView` -> memanggil `confirmDelete(transaction)`.
   - `AlertDialog` konfirmasi muncul. Jika pengguna menekan **Ya, Hapus**, data dihapus dari database (`whereClause = "id=?"` pada SQLite, `@Delete` pada Room) dan daftar serta saldo diperbarui.

---

## 3. Perbedaan Singkat SQLite vs Room

- **SQLite (`SQLiteOpenHelper`)** membutuhkan kode manual untuk membuat tabel (`execSQL`), membungkus data ke `ContentValues`, membaca `Cursor`, dan menutup `Cursor` secara eksplisit.
- **Room** menyederhanakan semuanya lewat anotasi (`@Entity`, `@Dao`, `@Database`), mengecek query SQL saat *compile-time*, serta langsung mengembalikan objek Kotlin (`List<Transaction>`) tanpa `Cursor`.

Lihat tabel perbandingan lengkap pada file [PERBANDINGAN.md](./PERBANDINGAN.md).

---

## 4. Latihan Debugging: Mengunduh `expense.db` & Membuka dengan SQLite Browser

Untuk memeriksa isi database SQLite secara langsung dari emulator atau perangkat Android:

1. Jalankan aplikasi **DompetKu** di Emulator/HP dan tambahkan minimal 1 transaksi agar file `expense.db` terbentuk.
2. Di **Android Studio**, buka panel **View > Tool Windows > Device Explorer** (pada versi lama bernama *Device File Explorer*).
3. Pilih perangkat/emulator yang sedang aktif di bagian atas Device Explorer.
4. Arahkan ke folder:
   - Versi SQLite: `data/data/com.example.modul7/databases/`
   - Versi Room: `data/data/com.example.modul7.room/databases/`
5. Di dalam folder `databases/`, Anda akan melihat file:
   - `expense.db`
   - (dan `expense.db-wal` / `expense.db-shm` jika mode WAL aktif)
6. Klik kanan pada `expense.db` -> pilih **Save As...** -> simpan ke folder lokal komputer (misalnya Desktop). *(Jika ada file `-wal` dan `-shm`, unduh juga ke folder yang sama).*
7. Buka aplikasi **DB Browser for SQLite** (SQLite Browser) di komputer Anda.
8. Klik **Open Database**, lalu pilih file `expense.db` yang baru diunduh.
9. Buka tab **Browse Data** dan pilih tabel **`transactions`** untuk melihat seluruh baris data (`id`, `judul`, `nominal`, `kategori`, `tipe`, `tanggal`) secara langsung.

---

## 5. Cara Menjalankan Project

### Menggunakan Android Studio (1 Project dengan 2 Module)
Buka folder `modul7` di Android Studio dan tunggu Gradle Sync selesai. Pada menu **Run Configuration** di toolbar atas, pilih salah satu module untuk dijalankan:
1. **`app`** — Versi SQLite (`com.example.modul7`)
2. **`SQLiteDemoRoom`** — Versi Room (`com.example.modul7.room`)

### Menggunakan Terminal (Gradle CLI)
```powershell
cd modul7

# Build kedua module sekaligus
.\gradlew.bat :app:assembleDebug :SQLiteDemoRoom:assembleDebug
```
