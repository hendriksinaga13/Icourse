# iCourse (Ika Course) — Portal Web Admin & Guru (TypeScript)

Portal web berbasis **React + TypeScript + Vite + Firebase Web SDK** yang terhubung langsung ke database Cloud Firestore yang sama dengan aplikasi Android iCourse.

## Pemisahan Platform
- **Aplikasi Android**: Fokus 100% untuk **Orang Tua** dan **Siswa** (Login Gmail, profil anak, batas waktu belajar, video tutorial Media3, kuis, kelas live).
- **Portal Web (`web-admin/`)**: Fokus 100% untuk **Admin** dan **Guru Terverifikasi**.

## Build & Deploy Otomatis di GitHub (GitHub Pages)
Repositori sudah dilengkapi workflow `.github/workflows/deploy-web-admin.yml`:
1. Push proyek ini ke GitHub melalui tombol **GitHub** di AI Studio.
2. Di repositori GitHub Anda, buka **Settings -> Secrets and variables -> Actions**, lalu tambahkan **Repository secrets**:
   - `VITE_FIREBASE_API_KEY` (dari Firebase Console -> Project Settings -> Web App)
   - `VITE_FIREBASE_APP_ID` (dari Firebase Console -> Project Settings -> Web App)
3. Buka **Settings -> Pages**, pilih **Source: GitHub Actions**.
4. Setiap push ke `main`/`master` (atau klik **Run workflow** di tab **Actions**), GitHub otomatis mem-build `web-admin/` dan menayangkannya di GitHub Pages.
5. Tambahkan domain GitHub Pages Anda (misal `username.github.io`) ke **Firebase Console -> Authentication -> Settings -> Authorized domains** agar Login Google berjalan lancar.

## Cara Menjalankan di Lokal
```bash
cd web-admin
cp .env.example .env
# Isi VITE_FIREBASE_API_KEY dan VITE_FIREBASE_APP_ID di .env
npm install
npm run dev
```
