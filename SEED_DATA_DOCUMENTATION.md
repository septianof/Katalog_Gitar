# Seed Data Gitar - Dokumentasi

## ✅ Yang Sudah Dibuat

### 1. Struktur Database
- **Database Version**: Upgraded dari 3 → 4
- **Tables**: users, categories, guitars
- **Seed Data**:
  - 1 User (owner)
  - 4 Categories (Akustik, Elektrik, Klasik, Bass)
  - 8 Guitars (2 per category)

### 2. Folder Structure
```
app/src/main/assets/seed_images/
├── README.md (instruksi)
├── guitar_1.jpg (Yamaha F310 - Akustik)
├── guitar_2.jpg (Takamine GD20-NS - Akustik)
├── guitar_3.jpg (Fender Stratocaster - Elektrik)
├── guitar_4.jpg (Gibson Les Paul - Elektrik)
├── guitar_5.jpg (Yamaha C40 - Klasik)
├── guitar_6.jpg (Cordoba C5 - Klasik)
├── guitar_7.jpg (Fender Precision Bass - Bass)
└── guitar_8.jpg (Ibanez SR300E - Bass)
```

### 3. Seed Data Details

#### Gitar Akustik (categoryId = 1)
1. **Yamaha F310** - Rp 1.500.000
   - Entry-level, cocok pemula
   - Spec: Spruce Top, Meranti Back/Sides

2. **Takamine GD20-NS** - Rp 3.200.000
   - Dreadnought, tone warm
   - Spec: Solid Spruce Top, Mahogany Back/Sides

#### Gitar Elektrik (categoryId = 2)
3. **Fender Stratocaster** - Rp 8.500.000
   - Legendaris, versatile
   - Spec: Alder Body, 3 Single-Coil Pickups

4. **Gibson Les Paul Standard** - Rp 25.000.000
   - Premium, sustain luar biasa
   - Spec: Mahogany Body with Maple Top, 2 Humbucker

#### Gitar Klasik (categoryId = 3)
5. **Yamaha C40** - Rp 1.200.000
   - Nylon string, pemula
   - Spec: Spruce Top, Nylon Strings

6. **Cordoba C5** - Rp 4.500.000
   - Handmade, concert-level
   - Spec: Solid Cedar Top, Mahogany Back/Sides

#### Gitar Bass (categoryId = 4)
7. **Fender Precision Bass** - Rp 7.500.000
   - 4-string, punchy tone
   - Spec: Alder Body, Split Single-Coil Pickup

8. **Ibanez SR300E** - Rp 4.200.000
   - Modern, slim neck
   - Spec: Mahogany Body, Active Electronics

---

## 📝 TODO: Download Gambar dari Figma

### Langkah-langkah:
1. Buka Figma design Anda
2. Pilih/Export 8 gambar gitar
3. Rename sesuai list di atas (guitar_1.jpg s/d guitar_8.jpg)
4. Copy ke folder: `app/src/main/assets/seed_images/`
5. **Hapus file placeholder yang ada** (file kosong saat ini)
6. Rebuild app

### Spesifikasi Gambar:
- Format: JPG atau PNG
- Ukuran: 800x800px (1:1 ratio recommended)
- Max size: 500KB per image
- Quality: Medium-High (untuk balance antara kualitas & size)

---

## 🔧 Cara Kerja

### Saat Database Pertama Kali Dibuat:
1. `AppDatabase.onCreate()` dipanggil
2. Helper function `copyAssetToInternalStorage()` copy gambar dari assets → internal storage
3. Path absolut internal storage disimpan ke database
4. Seed data 8 gitar diinsert ke database

### Format Path yang Disimpan:
```kotlin
"/data/user/0/com.universitaskuningan.katalog_gitar/files/seed_guitar_1.jpg"
```

### Untuk Menampilkan Gambar di UI:
```kotlin
// Load image from internal storage path
val file = File(guitar.image)
if (file.exists()) {
    // Use Glide/Coil/Picasso to load
    Glide.with(context)
        .load(file)
        .into(imageView)
} else {
    // Show placeholder
    imageView.setImageResource(R.drawable.placeholder)
}
```

---

## 🚨 Error Handling

Jika copy image gagal (file tidak ada di assets), seed guitars akan **di-skip** dan tidak akan crash app. User dan categories tetap ter-seed dengan benar.

---

## 🔄 Reset Database

Untuk reset dan re-seed database:
1. Uninstall app dari device/emulator
2. Atau: Clear app data di Settings
3. Install ulang
4. Database akan dibuat ulang dengan seed data baru

---

## 📊 Database Version History

- **v1**: Initial (users only)
- **v2**: Added users with session
- **v3**: Added categories and guitars (tanpa seed guitars)
- **v4**: Added guitar seed data (8 guitars) ← CURRENT

---

## 🎯 Next Steps

1. [ ] Download & replace placeholder images dari Figma
2. [ ] Test app dengan gambar real
3. [ ] Implement UI untuk tampilkan list guitars
4. [ ] Implement detail guitar page
5. [ ] Implement CRUD guitar (untuk owner/admin)
6. [ ] Implement search & filter by category

