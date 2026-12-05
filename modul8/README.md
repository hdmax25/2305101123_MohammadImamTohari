# MyWebServiceApp — Sistem Antrean & Servis Gadget/Laptop

Aplikasi Android (Kotlin + Retrofit2 + Material Design 3) yang terhubung ke RESTful API buatan sendiri menggunakan **Node.js + Express.js** dengan penyimpanan permanen berbasis file JSON (`myapi/data.json`).

## Struktur Project

```text
MyWebServiceApp/ (modul8)
├── myapi/                          # Backend RESTful API (Node.js + Express)
│   ├── package.json
│   ├── data.json                   # Penyimpanan permanen data antrean servis
│   └── server.js
├── app/src/main/
│   ├── java/com/example/mywebserviceapp/
│   │   ├── MainActivity.kt
│   │   ├── ApiService.kt
│   │   └── adapter/ServisAdapter.kt
│   ├── res/layout/
│   │   ├── activity_main.xml
│   │   ├── item_servis.xml
│   │   └── dialog_edit_servis.xml
│   └── AndroidManifest.xml
└── README.md
```

---

## Cara Menjalankan Backend (`myapi/`)

1. Buka terminal dan masuk ke folder `myapi`:
   ```bash
   cd myapi
   ```
2. Install dependensi Express:
   ```bash
   npm install
   ```
   *(Atau jika baru menginisialisasi dari awal: `npm init -y && npm install express`)*
3. Jalankan server:
   ```bash
   node server.js
   ```
4. Jika berhasil, terminal akan menampilkan:
   ```text
   Server running at http://localhost:3000
   ```

---

## Cara Menjalankan Aplikasi Android

1. Buka folder `modul8` di **Android Studio** dan lakukan **Sync Project with Gradle Files**.
2. Pastikan server Node.js (`myapi/server.js`) sudah berjalan.
3. Konfigurasi `BASE_URL` di `MainActivity.kt`:
   - **Emulator Android**: gunakan `http://10.0.2.2:3000/` (sudah menjadi default).
   - **HP Asli (Physical Device)**: ganti `BASE_URL` ke IP lokal komputer Anda (contoh: `http://192.168.1.10:3000/`), lalu pastikan HP dan komputer berada di jaringan Wi-Fi yang sama serta port `3000` tidak diblokir firewall.
4. Jalankan aplikasi (`Run 'app'`).

---

## Dokumentasi Endpoint & Pengujian Postman

Base URL (Postman di komputer lokal): `http://localhost:3000`

### 1. Ambil Semua Antrean Servis (`GET /api/data`)
- **URL**: `http://localhost:3000/api/data`
- **Method**: `GET`
- **Response (`200 OK`)**:
  ```json
  {
    "message": "Data antrean servis berhasil diambil",
    "data": [
      {
        "id": 1,
        "namaPelanggan": "Budi Santoso",
        "perangkat": "Laptop ASUS ROG Strix",
        "keluhan": "Overheat dan kipas berisik saat gaming",
        "statusServis": "Dikerjakan"
      }
    ]
  }
  ```

### 2. Tambah Tiket Servis Baru (`POST /api/data`)
- **URL**: `http://localhost:3000/api/data`
- **Method**: `POST`
- **Headers**: `Content-Type: application/json`
- **Body (raw JSON)**:
  ```json
  {
    "namaPelanggan": "Andi Wijaya",
    "perangkat": "Laptop Lenovo ThinkPad X1",
    "keluhan": "Keyboard beberapa tombol tidak berfungsi",
    "statusServis": "Menunggu"
  }
  ```
- **Validasi**: jika salah satu field kosong, server mengembalikan status `400 Bad Request`.

### 3. Update Data / Status Servis (`PUT /api/data/:id`)
- **URL**: `http://localhost:3000/api/data/1`
- **Method**: `PUT`
- **Headers**: `Content-Type: application/json`
- **Body (raw JSON)**:
  ```json
  {
    "namaPelanggan": "Budi Santoso",
    "perangkat": "Laptop ASUS ROG Strix",
    "keluhan": "Overheat dan kipas berisik saat gaming",
    "statusServis": "Selesai"
  }
  ```
- **Validasi**: mengembalikan `404 Not Found` jika `id` tidak ditemukan.

### 4. Hapus Antrean Servis (`DELETE /api/data/:id`)
- **URL**: `http://localhost:3000/api/data/1`
- **Method**: `DELETE`
- **Validasi**: mengembalikan `404 Not Found` jika `id` tidak ditemukan.
