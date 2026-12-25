# 🏛️ JejakBudaya

**JejakBudaya** adalah aplikasi Android wisata budaya dan informasi kampus berbasis **Java/XML** yang terintegrasi dengan backend **PHP Native** dan database **MySQL**. Aplikasi ini dirancang untuk membantu wisatawan menjelajahi destinasi budaya di Yogyakarta (seperti Keraton Yogyakarta, Taman Sari, dan Kampus UST Tamansiswa), mengenal produk UMKM lokal (Batik dan Gudeg), serta belajar melalui fitur gamifikasi kuis.

---

## 📑 Daftar Isi
1. [Fitur Utama](#-fitur-utama)
2. [Arsitektur & Teknologi](#%EF%B8%8F-arsitektur--teknologi)
3. [Struktur Proyek](#-struktur-proyek)
4. [Panduan Instalasi Lokal](#-panduan-instalasi-lokal)
5. [Tangkapan Layar](#-tangkapan-layar)
6. [Pengembang](#-pengembang)

---

## ✨ Fitur Utama

### 👤 Peran Wisatawan (User)
* **Autentikasi:** Halaman masuk (`LoginActivity`) untuk membedakan hak akses Wisatawan dan Admin.
* **Beranda & UMKM:** Menampilkan daftar destinasi budaya, informasi kampus, serta katalog produk UMKM lokal.
* **Peta Interaktif (OSMDroid):** Menampilkan titik lokasi wisata (*multi-marker*) lengkap dengan fitur navigasi rute.
* **Detail Lokasi & Check-in:** Informasi lengkap setiap destinasi yang dilengkapi fitur *check-in* menggunakan kamera.
* **Gamifikasi Kuis:** Permainan interaktif **Pasangkan Budaya** beserta pencatatan **Riwayat Skor Kuis**.
* **Navigasi Cepat:** Akses langsung ke fitur kuis dan bantuan dari antarmuka utama.

### 🔐 Peran Admin
* **Proteksi Akses:** Validasi sesi dan otorisasi khusus admin melalui backend (`login.php` & `wajib_admin.php`).
* **Manajemen Data (CRUD):** Menambah, memperbarui, dan menghapus data destinasi wisata budaya serta konten terkait yang langsung tersimpan di MySQL.

---

## 🛠️ Arsitektur & Teknologi

| Komponen | Teknologi |
| :--- | :--- |
| **Frontend (Mobile)** | Android Studio, Java, XML |
| **Peta & Navigasi** | OSMDroid |
| **Backend (API)** | PHP Native |
| **Database** | MySQL (`jejakbudaya.sql`) |
| **Version Control** | Git & GitHub |

---

## 📂 Struktur Proyek

```text
JejakBudaya/
├── app/                                # Kode sumber aplikasi Android
│   └── src/main/
│       ├── java/.../
│       │   ├── MainActivity.java       # Pengatur navigasi utama
│       │   ├── LoginActivity.java      # Halaman login & peran pengguna
│       │   ├── BerandaFragment.java    # Beranda wisata & UMKM
│       │   ├── PetaFragment.java       # Peta interaktif OSMDroid
│       │   ├── DetailLokasiFragment.java # Detail destinasi & check-in
│       │   ├── RuteFragment.java       # Tampilan rute lokasi
│       │   ├── PasangkanBudayaFragment.java # Gamifikasi kuis
│       │   ├── KenaliObjekFragment.java # Fitur pengenalan objek
│       │   ├── LokasiAdapter.java      # Adapter daftar lokasi
│       │   └── ApiConfig.java          # Konfigurasi URL endpoint API
│       └── res/layout/                 # Desain antarmuka (XML)
├── api/                                # Backend PHP Native
│   ├── login.php                       # Endpoint autentikasi
│   ├── wajib_admin.php                 # Middleware proteksi admin
│   └── ...                             # Endpoint CRUD data budaya
├── screenshots/                        # Gambar pratinjau aplikasi
├── jejakbudaya.sql                     # Ekspor database MySQL
└── README.md                           # Dokumentasi proyek
