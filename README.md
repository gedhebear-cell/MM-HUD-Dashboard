# MM HUD Dashboard — Android project

Project Android native WebView untuk head unit AC8227L, Android 10, layar 1280x720.

## Fitur versi 1
- Dashboard full-screen landscape.
- Jam/tanggal lokal.
- Speedometer GPS melalui Android LocationManager.
- Indikator volume musik Android (dibaca dari AudioManager).
- Menu aplikasi yang memuat aplikasi launcher terpasang dan mencoba membukanya.
- Tidak mengganti launcher, firmware, atau aplikasi bawaan.

## Cara membuka dan membangun APK
1. Ekstrak ZIP ini di komputer Windows.
2. Instal Android Studio.
3. Buka Android Studio → Open → pilih folder `MM_HUD_Dashboard`.
4. Tunggu Gradle Sync selesai. Jika diminta, instal Android SDK Platform 34 dan Android Gradle Plugin yang disarankan Android Studio.
5. Pilih Build → Build Bundle(s) / APK(s) → Build APK(s).
6. APK debug akan berada di `app/build/outputs/apk/debug/app-debug.apk`.
7. Salin APK ke flashdisk atau kirim ke head unit, lalu buka melalui File Manager untuk memasang.
8. Saat pertama kali dijalankan, izinkan akses lokasi. Pastikan GPS aktif dan head unit mendapat pandangan langit yang cukup.

## Catatan penting
- File ini adalah **source project**, bukan APK yang sudah dikompilasi.
- Pembuatan APK membutuhkan Android SDK/Gradle melalui Android Studio. Lingkungan pembuatan di sini tidak memiliki Android SDK, jadi APK belum dapat dikompilasi dan diuji di perangkat.
- Beberapa firmware AC8227L membatasi GPS internal atau menampilkan data kecepatan hanya setelah GPS lock. Uji saat kendaraan diam/aman terlebih dahulu; jangan mengoperasikan aplikasi saat mengemudi.
- Kecepatan GPS bisa terlambat atau tidak tersedia di dalam ruangan/terowongan.
- Indikator volume membaca STREAM_MUSIC Android. Integrasi tombol setir dan volume tergantung firmware/CAN dan tetap menggunakan kontrol asli kendaraan.
- Ikon menu aplikasi versi awal memakai simbol generik, bukan ikon aplikasi asli.
- Aplikasi belum disetel untuk mulai otomatis saat head unit menyala. Itu dapat ditambahkan setelah pengujian instalasi dan kompatibilitas.


## Build APK online tanpa Android Studio (GitHub Actions)
Project ini sudah menyertakan workflow `.github/workflows/build-apk.yml`.

1. Buat akun / masuk ke GitHub.
2. Buat repository baru, misalnya `mm-hud-dashboard`.
3. Upload seluruh isi folder project (termasuk folder tersembunyi `.github`) ke repository.
4. Buka tab **Actions** pada repository. Jika diminta, pilih **I understand my workflows, go ahead and enable them**.
5. Pilih workflow **Build MM HUD APK**, lalu tekan **Run workflow** (atau tunggu build otomatis setelah push).
6. Buka hasil run yang selesai, cari bagian **Artifacts**, lalu unduh `MM-HUD-Dashboard-debug`.
7. Ekstrak ZIP artifact; di dalamnya ada `app-debug.apk`.

Build dilakukan oleh GitHub Actions di server, bukan di komputer lokal. APK debug ini untuk uji coba internal, belum merupakan APK rilis bertanda tangan untuk distribusi umum.
