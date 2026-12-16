# iCourse (Ika Course) — Portal Web Admin & Guru (TypeScript)

Portal web berbasis **React + TypeScript + Vite + Firebase Web SDK** yang terhubung langsung ke database Cloud Firestore yang sama dengan aplikasi Android iCourse.

## Pemisahan Platform
- **Aplikasi Android**: Fokus 100% untuk **Orang Tua** dan **Siswa** (Login Gmail, profil anak, batas waktu belajar, video tutorial Media3, kuis, kelas live).
- **Portal Web (`web-admin/`)**: Fokus 100% untuk **Admin** dan **Guru Terverifikasi**.

## Build & Deploy Otomatis di GitHub (GitHub Pages)
Repositori sudah dilengkapi workflow `.github/workflows/deploy-web-admin.yml` yang otomatis mengonfigurasi `.env.production` Firebase Web dari `app/google-services.json` dan `app/src/main/res/values/firebase_applet_config.xml` (atau dari GitHub Repository Secrets `VITE_FIREBASE_API_KEY` & `VITE_FIREBASE_APP_ID` jika Anda mengisinya secara manual):
1. Push proyek ini ke GitHub melalui tombol **GitHub** di AI Studio.
2. Di repositori GitHub Anda, buka **Settings → Pages → Source**, lalu pilih **GitHub Actions**.
3. Setiap push ke `main`/`master` (atau klik **Run workflow** di tab **Actions**), GitHub otomatis mem-build `web-admin/` dan menayangkannya di GitHub Pages.
4. Tambahkan domain GitHub Pages Anda (misal `username.github.io`) ke **Firebase Console → Authentication → Settings → Authorized domains** agar Login Google berjalan lancar.

## Cara Menjalankan di Lokal
File `web-admin/.env` sudah terkonfigurasi untuk lokal (diabaikan oleh `.gitignore`). Jalankan:
```bash
cd web-admin
npm install
npm run dev
```
