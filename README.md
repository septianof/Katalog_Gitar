# 🎸 Katalog Gitar

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org/)
[![API](https://img.shields.io/badge/API-30%2B-brightgreen.svg)](https://android-arsenal.com/api?level=30)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Aplikasi Android modern untuk mengelola katalog gitar dengan fitur lengkap CRUD (Create, Read, Update, Delete). Dibangun menggunakan Kotlin dan Room Database dengan arsitektur yang clean dan user-friendly interface.

## 📱 Screenshots
<p align="center">
  <img src="app/src/main/res/drawable/screenshot.png" width="250">
</p>

## ✨ Fitur Utama

### 🎯 Manajemen Gitar
- ✅ **Tambah Gitar Baru** - Input data lengkap dengan upload gambar dari gallery/camera
- ✅ **Lihat Detail Gitar** - Informasi lengkap termasuk harga, spesifikasi, dan kategori
- ✅ **Edit Gitar** - Update informasi gitar yang sudah ada
- ✅ **Hapus Gitar** - Hapus gitar dari katalog dengan konfirmasi
- ✅ **Search & Filter** - Cari gitar berdasarkan nama atau kategori

### 📂 Manajemen Kategori
- ✅ **4 Kategori Default** - Akustik, Elektrik, Klasik, Bass
- ✅ **CRUD Kategori** - Tambah, edit, dan hapus kategori custom
- ✅ **Kategori Counter** - Jumlah gitar per kategori

### 👤 Autentikasi & Profil
- ✅ **Login System** - Autentikasi dengan username dan password (SHA-256 hashing)
- ✅ **Session Management** - Persistent login dengan SharedPreferences
- ✅ **Edit Profil** - Update nama dan avatar user
- ✅ **Ubah Password** - Ganti password dengan validasi
- ✅ **Logout** - Keluar dan hapus session

### 🏠 Dashboard & Statistik
- ✅ **Total Gitar** - Jumlah total gitar dalam katalog
- ✅ **Total Kategori** - Jumlah kategori yang tersedia
- ✅ **Recent Guitars** - 4 gitar terbaru dalam horizontal scroll
- ✅ **Quick Navigation** - Akses cepat ke halaman katalog

### 🎨 UI/UX
- ✅ **Material Design 3** - Modern dan clean interface
- ✅ **Dark Mode Support** - Tema gelap dan terang
- ✅ **Bottom Navigation** - Navigasi mudah antar halaman
- ✅ **Splash Screen** - Animated splash screen dengan logo
- ✅ **Responsive Layout** - Adaptif untuk berbagai ukuran layar

## 🛠️ Tech Stack

### Core
- **Kotlin** - Programming language
- **Android SDK** - Min API 30 (Android 11), Target API 36
- **Material Design 3** - UI components

### Architecture & Libraries
- **Room Database** - Local SQLite database (version 2.6.1)
  - `room-runtime` - Core library
  - `room-ktx` - Kotlin extensions & Coroutines support
  - `room-compiler` - Annotation processor (KSP)
- **Coroutines** - Asynchronous programming
- **KSP** - Kotlin Symbol Processing (version 2.0.21-1.0.28)
- **AndroidX Libraries**
  - `core-ktx` - Kotlin extensions
  - `appcompat` - Backward compatibility
  - `constraintlayout` - Flexible layouts
  - `activity` - Activity management
  - `core-splashscreen` - Splash screen API

### Security
- **SHA-256** - Password hashing untuk keamanan

## 📦 Struktur Database

### Entity Relationship Diagram

```
┌─────────────────┐
│     users       │
├─────────────────┤
│ id (PK)         │
│ username (UQ)   │
│ name            │
│ password        │
│ role            │
│ avatar          │
└─────────────────┘

┌─────────────────┐       ┌─────────────────┐
│   categories    │       │     guitars     │
├─────────────────┤       ├─────────────────┤
│ id (PK)         │◄──────│ id (PK)         │
│ name            │       │ name            │
└─────────────────┘       │ categoryId (FK) │
                          │ price           │
                          │ description     │
                          │ specification   │
                          │ image           │
                          └─────────────────┘
```

### Tables

#### 1. **users**
| Column   | Type    | Description                    |
|----------|---------|--------------------------------|
| id       | INT     | Primary Key (Auto Increment)   |
| username | TEXT    | Username unik (Index)          |
| name     | TEXT    | Nama lengkap user              |
| password | TEXT    | Password (SHA-256 hashed)      |
| role     | TEXT    | Role user (owner)              |
| avatar   | TEXT    | Path foto profil (nullable)    |

#### 2. **categories**
| Column | Type | Description                  |
|--------|------|------------------------------|
| id     | INT  | Primary Key (Auto Increment) |
| name   | TEXT | Nama kategori                |

#### 3. **guitars**
| Column        | Type   | Description                      |
|---------------|--------|----------------------------------|
| id            | INT    | Primary Key (Auto Increment)     |
| name          | TEXT   | Nama gitar                       |
| categoryId    | INT    | Foreign Key ke categories (id)   |
| price         | DOUBLE | Harga gitar (Rupiah)             |
| description   | TEXT   | Deskripsi gitar                  |
| specification | TEXT   | Spesifikasi teknis               |
| image         | TEXT   | Path gambar di internal storage  |

## 🗂️ Seed Data (Data Default)

### Default User
```kotlin
Username: owner
Password: owner123
Name: Septiano Ferdiansyah
Role: owner
```

### Default Categories
1. **Akustik** - Gitar akustik
2. **Elektrik** - Gitar elektrik
3. **Klasik** - Gitar klasik (nylon string)
4. **Bass** - Gitar bass

### Default Guitars (8 Items)

#### Kategori: Akustik
1. **Yamaha F310** - Rp 1.500.000
   - Entry-level, cocok pemula
   - Spec: Spruce Top, Meranti Back/Sides

2. **Takamine GD20-NS** - Rp 3.200.000
   - Dreadnought, tone warm
   - Spec: Solid Spruce Top, Mahogany Back/Sides

#### Kategori: Elektrik
3. **Fender Stratocaster** - Rp 8.500.000
   - Legendaris, versatile
   - Spec: Alder Body, 3 Single-Coil Pickups

4. **Gibson Les Paul Standard** - Rp 25.000.000
   - Premium, sustain luar biasa
   - Spec: Mahogany Body with Maple Top, 2 Humbucker

#### Kategori: Klasik
5. **Yamaha C40** - Rp 1.200.000
   - Nylon string, pemula
   - Spec: Spruce Top, Nylon Strings

6. **Cordoba C5** - Rp 4.500.000
   - Handmade, concert-level
   - Spec: Solid Cedar Top, Mahogany Back/Sides

#### Kategori: Bass
7. **Fender Precision Bass** - Rp 7.500.000
   - 4-string, punchy tone
   - Spec: Alder Body, Split Single-Coil Pickup

8. **Ibanez SR300E** - Rp 4.200.000
   - Modern, slim neck
   - Spec: Mahogany Body, Active Electronics

## 🚀 Instalasi & Setup

### Prerequisites
- Android Studio Ladybug | 2024.2.1 atau lebih baru
- JDK 11 atau lebih baru
- Android SDK API 30 atau lebih tinggi
- Gradle 8.x

### Langkah Instalasi

1. **Clone Repository**
   ```bash
   git clone https://github.com/yourusername/katalog-gitar.git
   cd katalog-gitar
   ```

2. **Buka dengan Android Studio**
   - File → Open → Pilih folder project
   - Wait for Gradle sync

3. **Setup Seed Images (Optional)**
   
   Jika ingin menggunakan gambar custom untuk seed data:
   ```
   app/src/main/assets/seed_images/
   ├── guitar_1.png
   ├── guitar_2.png
   ├── guitar_3.png
   ├── guitar_4.png
   ├── guitar_5.png
   ├── guitar_6.png
   ├── guitar_7.png
   └── guitar_8.png
   ```
   > **Note**: Aplikasi akan tetap berjalan meskipun tanpa gambar seed. Error copy image akan di-catch dan skip.

4. **Build & Run**
   ```bash
   # Via Android Studio
   Run → Run 'app' (Shift+F10)
   
   # Via Terminal
   ./gradlew assembleDebug
   ./gradlew installDebug
   ```

5. **Login ke Aplikasi**
   ```
   Username: owner
   Password: owner123
   ```

## 👨‍💻 Developer

**Septiano Ferdiansyah**
- Universitas Kuningan
- Praktikum Bahasa Pemrograman 3
- Semester 5 - 2026
