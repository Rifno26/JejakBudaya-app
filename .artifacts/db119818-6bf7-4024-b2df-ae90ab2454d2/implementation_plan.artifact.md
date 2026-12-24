# Perbaikan Tampilan Beranda: Scroll RecyclerView di Portrait & Optimasi Landscape

## Problem
Setelah perubahan sebelumnya yang membungkus `fragment_beranda.xml` dengan `ScrollView` dan menonaktifkan *nested scrolling* RecyclerView:
1. Di mode **Portrait**, daftar destinasi dan UMKM (`rvLokasi`) tidak dapat digeser (*scroll*) dengan benar dan gambar kartu terpotong.
2. Di mode **Landscape**, ruang vertikal terbatas membuat daftar perlu dapat digeser.

## Proposed Changes

### 1. Layout Portrait (`com.example.jejakbudaya`)
#### [MODIFY] [fragment_beranda.xml](file:///C:/Users/LENOVO/AndroidStudioProjects/Jejakbudaya/app/src/main/res/layout/fragment_beranda.xml)
- Kembalikan struktur root ke `LinearLayout` dengan `layout_height="match_parent"`.
- Kembalikan `RecyclerView` (`rvLokasi`) ke `layout_height="0dp"` dan `layout_weight="1"`. Ini memastikan `RecyclerView` memiliki mekanisme *scroll* mandiri yang sangat mulus dan tidak memotong gambar di mode potret.

### 2. Layout Landscape (`com.example.jejakbudaya`)
#### [NEW] [fragment_beranda.xml (land)](file:///C:/Users/LENOVO/AndroidStudioProjects/Jejakbudaya/app/src/main/res/layout-land/fragment_beranda.xml)
- Buat versi khusus landscape dengan `ScrollView` sebagai root, header yang lebih ringkas, dan tinggi RecyclerView yang responsif sehingga dapat di-scroll di layar lanskap.

## Verification Plan

### Automated Tests
- Build project using Gradle (`:app:assembleDebug`) to ensure no layout resource compilation errors.

### Manual Verification
- Jalankan aplikasi di mode potret (*portrait*): pastikan daftar destinasi/UMKM dapat di-scroll dengan mulus dan gambar tampil utuh.
- Putar ke mode lanskap (*landscape*): pastikan tampilan beranda menyesuaikan dengan baik.
