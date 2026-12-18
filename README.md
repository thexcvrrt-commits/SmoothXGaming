# SmoothX Gaming

Aplikasi Android native Kotlin + Jetpack Compose.

## Build APK tanpa Android Studio (GitHub Actions)
1. Buat akun / login ke GitHub.
2. Buat repository baru, misalnya `SmoothXGaming`.
3. Upload seluruh isi folder project ini ke repository (termasuk folder `.github`).
4. Buka tab **Actions** di repository.
5. Pilih workflow **Build SmoothX APK**.
6. Tekan **Run workflow** dan tunggu sampai selesai.
7. Buka hasil run yang sukses, lalu unduh artifact **SmoothXGaming-debug-apk**.
8. Ekstrak ZIP artifact untuk mendapatkan `app-debug.apk`, lalu install di Android.

Workflow menggunakan GitHub-hosted runner, Java 17, dan Gradle 8.9. Tidak perlu memasang Android Studio atau Android SDK di komputer sendiri.

## Build lokal
Buka project dengan Android Studio, atau gunakan Gradle 8.9 + Android SDK 35 dan jalankan `gradle assembleDebug`.

## Fitur
- Dashboard Smooth Mode (status UI aplikasi; tidak memodifikasi sistem/game)
- Launcher Free Fire / Free Fire MAX
- Informasi model Android dan refresh rate layar
- Shortcut ke pengaturan display, baterai, dan info aplikasi
- Tidak mengubah DPI, resolusi, file game, memori game, atau sensitivitas global

## Catatan teknis
Android membatasi aplikasi pihak ketiga untuk memaksa FPS game lain, membersihkan RAM aplikasi lain, atau mengubah touch sampling rate global. Tombol Smooth Mode pada versi ini mengaktifkan status mode di dalam aplikasi saja; shortcut tools membuka pengaturan Android yang relevan. Refresh rate layar bukan FPS aktual game.
