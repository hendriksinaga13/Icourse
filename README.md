# iCourse (Ika Course)

Ekosistem bimbel online ramah anak untuk jenjang TK–SMA (aktif SD Kelas 4–6: Matematika, IPA, Bahasa Indonesia) dengan arsitektur dua platform yang berbagi satu database **Firebase Cloud Firestore** dan **Firebase Authentication (Google Sign-In)**:

- **Aplikasi Android (`app/`)** — Kotlin & Jetpack Compose untuk **Orang Tua** dan **Siswa**:
  - Login aman dengan Google Sign-In (`CredentialManager`)
  - Profil anak, PIN Orang Tua 4-digit, batas durasi belajar harian, dan persetujuan perekaman privat
  - Pemutar video tutorial terintegrasi (**YouTube Embed**, **Bunny Stream HLS `.m3u8`**, dan **MP4 HTTPS** dengan Media3 ExoPlayer)
  - Kuis interaktif dengan pembahasan, rangkuman materi, serta sistem bintang & lencana
  - Pemesanan kelas live privat/kelompok kecil/reguler dan manajemen langganan
- **Portal Web (`web-admin/`)** — React, TypeScript & Vite untuk **Admin** dan **Guru Terverifikasi**:
  - Panel Admin untuk mengelola kurikulum TK–SMA, bab video tutorial, soal kuis, verifikasi guru, voucher promo, permohonan refund, dan laporan keamanan
  - Panel Guru untuk membuka jadwal sesi kelas live (Zoom / Google Meet), memantau peserta terdaftar, dan mencatat kehadiran serta laporan belajar untuk Orang Tua

## Deployment Portal Web ke GitHub Pages

Workflow `.github/workflows/deploy-web-admin.yml` secara otomatis mem-build folder `web-admin/` dan menayangkannya ke GitHub Pages setiap kali ada push ke branch `main` atau `master`:

1. Pada repositori GitHub Anda, buka **Settings → Pages → Source**, lalu pilih **GitHub Actions**.
2. Jalankan workflow atau lakukan push perubahan ke `main`/`master`.
3. Daftarkan domain GitHub Pages Anda (misal `username.github.io`) pada **Firebase Console → Authentication → Settings → Authorized domains** agar Login Google berjalan lancar.
