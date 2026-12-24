# C0m0t

Aplikasi pengunduh media untuk Android yang dirancang agar cepat dipakai: tinggal **Bagikan (Share)** link dari aplikasi lain atau tempel langsung, pilih mode **Max HD** atau **Audio MP3**, pantau progres secara *real-time*, lalu simpan hasilnya ke folder `Download` dengan pemicu scan media otomatis.

> **Status proyek:** Tahap pengembangan / eksperimental (dibangun dan diuji oleh `4rsy4`atau Ahmad Arif Project).

---

## Fitur Utama

* **Integrasi menu Share (`ACTION_SEND`):** Terima tautan teks/URL langsung dari menu *Bagikan* (misalnya TikTok, Instagram, YouTube) dan isi otomatis ke kolom input.
* **Dua mode unduhan:**
* **Video / Foto / File (Max HD):** Mengambil kombinasi terbaik (`bv*+ba/b`) dan menggabungkannya ke format `MP4`.
* **Audio MP3:** Mengekstrak audio (`-x`) ke format `MP3` kualitas tinggi.


* **Engine bawaan + auto-update:** Inisialisasi `YoutubeDL`, `FFmpeg`, dan `aria2c` dengan pengecekan pembaruan otomatis (serta *fallback* mode *offline* jika gagal memperbarui).
* **Log progres transparan:** Menampilkan persentase unduhan, baris status proses, dan daftar nama file yang baru selesai.
* **Scan media otomatis:** Memindai file hasil unduhan (mengabaikan file sementara seperti `.part`, `.ytdl`, `.tmp`) setelah selesai agar lebih cepat terbaca pemilih file / galeri / WhatsApp Story.
* **Antarmuka gelap ringkas:** Menggunakan `Theme.Material3.Dark.NoActionBar` dengan `windowSoftInputMode="adjustResize"` agar kolom input tidak tertutup keyboard.

---

## Struktur File Penting

```text
app/src/main/
├── AndroidManifest.xml                  # Izin, nama/ikon app, tema, intent-filter MAIN & SEND
└── res/
    └── layout/
        └── activity_main.xml              # Tata letak layar utama (input, mode, tombol, log)
java/com/arsya/downloader/
└── MainActivity.kt                      # Logika Share intent, engine init/update, unduh & scan media

```

---

## Cara Build & Menjalankan

1. *Clone* repositori ini lalu buka di **Android Studio** (pastikan SDK, NDK/ABI yang didukung *library* engine, dan Gradle sudah terpasang).
2. Periksa kecocokan *signature* `onNewIntent` pada `MainActivity.kt` dengan versi AndroidX di proyekmu (`Intent?` vs `Intent`).
3. Sambungkan perangkat Android atau jalankan emulator, lalu *build* & *install* APK.

---

## Konfigurasi & Catatan Teknis

* **Lokasi penyimpanan:** `Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)` dengan pola nama `%(title).100s.%(ext)s`.
* **Izin di `AndroidManifest.xml`:** Meminta `INTERNET`, serta `WRITE_EXTERNAL_STORAGE` (`maxSdkVersion="29"`) dan `READ_EXTERNAL_STORAGE` (`maxSdkVersion="32"`) untuk kompatibilitas versi lama.
* **Cadangan data:** `android:allowBackup="false"` dinonaktifkan.
* **Kompatibilitas pemilih media (mis. WhatsApp Story):** Meski scan media sudah dipicu, kemunculan file di pemilih aplikasi pihak ketiga tetap bisa dipengaruhi *codec* video hasil *merge* dan kebijakan penyimpanan tiap versi Android.

---

## Catatan Penggunaan & Etika

Gunakan **C0m0t** hanya untuk konten yang memang kamu miliki, berada di domain publik, atau memiliki izin untuk diunduh. Hormati hak cipta serta ketentuan layanan platform sumber.
