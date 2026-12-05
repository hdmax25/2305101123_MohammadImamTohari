# Perbandingan SQLite (Manual) vs Room Persistence Library

Dokumen ini membandingkan implementasi database lokal pada aplikasi **DompetKu** menggunakan **SQLiteOpenHelper** (`modul7`) dan **Room Persistence Library** (`SQLiteDemoRoom`).

## Tabel Perbandingan

| Aspek | SQLite (`SQLiteOpenHelper`) | Room Persistence Library |
| :--- | :--- | :--- |
| **Jumlah Kode / Boilerplate** | **Tinggi.** Harus menulis `SQLiteOpenHelper`, query `CREATE TABLE` manual, `ContentValues`, pemetaan kolom `Cursor`, serta menutup `Cursor` secara eksplisit. | **Minimal.** Cukup mendefinisikan `@Entity`, `@Dao` (interface), dan `@Database`. Room men-generate implementasi kode secara otomatis saat kompilasi. |
| **Keamanan Query (Compile-Time Check)** | **Tidak ada (Runtime only).** Salah ketik nama tabel, kolom, atau sintaks SQL baru ketahuan saat aplikasi dijalankan (*runtime crash*). | **Ada (Compile-time verification).** Setiap query di `@Query` diverifikasi terhadap skema `@Entity` saat proses build; typo langsung gagal di compile-time. |
| **Cara Membuat Tabel** | Menulis query SQL `CREATE TABLE ...` secara manual di dalam `onCreate(db: SQLiteDatabase)` menggunakan `db.execSQL()`. | Cukup memberi anotasi `@Entity(tableName = "transactions")` pada `data class` Kotlin beserta `@PrimaryKey`. |
| **Cara Migrasi Database** | Menulis logika manual di `onUpgrade(db, oldVersion, newVersion)` (misalnya `DROP TABLE` lalu `onCreate`, atau `ALTER TABLE` manual). | Menggunakan objek `Migration(startVersion, endVersion)` atau *AutoMigration* yang terstruktur dan dapat diuji dengan `MigrationTestHelper`. |
| **Penggunaan Cursor vs Objek Langsung** | Menggunakan `Cursor` (`db.query(...)`), membaca indeks kolom (`getColumnIndexOrThrow`), mengonversi ke objek satu per satu, dan **wajib** menutup `Cursor`. | **Objek langsung.** DAO langsung mengembalikan `List<Transaction>` atau `Transaction` tanpa menyentuh `Cursor` atau `ContentValues`. |
| **Dukungan LiveData / Flow** | **Tidak tersedia secara bawaan.** Harus memanggil query ulang secara manual setelah `insert`/`update`/`delete` atau membuat mekanisme observer sendiri. | **Didukung penuh secara native.** Query di `@Dao` dapat langsung mengembalikan `Flow<List<Transaction>>` atau `LiveData<List<Transaction>>` yang otomatis memperbarui UI saat data berubah. |

---

## Kelebihan dan Kekurangan

### 1. SQLite (`SQLiteOpenHelper`)
**Kelebihan:**
- Tidak memerlukan dependensi tambahan maupun annotation processor (KSP/Kapt), sehingga ukuran APK sedikit lebih ringan.
- Memberikan kontrol penuh terhadap eksekusi SQL mentah dan manajemen `SQLiteDatabase`.
- Sangat baik untuk memahami konsep fundamental database relasional di Android.

**Kekurangan:**
- Banyak kode berulang (*boilerplate*) untuk konversi `ContentValues` dan `Cursor`.
- Rawan error *runtime* akibat salah ketik nama kolom/tabel atau lupa menutup `Cursor`.
- Tidak mendukung `LiveData`/`Flow` secara langsung dan migrasi skema lebih rawan kesalahan.

### 2. Room Persistence Library
**Kelebihan:**
- Mengurangi *boilerplate* secara drastis dan membuat kode lebih bersih serta mudah dirawat (*maintainable*).
- Validasi query SQL pada saat kompilasi (*compile-time safety*).
- Terintegrasi mulus dengan Kotlin Coroutines (`suspend`), `Flow`, dan `LiveData`.
- Secara default mencegah query berat dijalankan di *Main Thread* (UI Thread).

**Kekurangan:**
- Memerlukan dependensi tambahan (`room-runtime`, `room-ktx`, `room-compiler`) serta plugin `KSP` atau `Kapt`.
- Waktu kompilasi sedikit lebih lama karena proses *code generation*.
