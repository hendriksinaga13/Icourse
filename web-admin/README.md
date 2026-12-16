# iCourse (Ika Course) — Portal Web Admin & Guru (TypeScript)

Portal web berbasis **React + TypeScript + Vite + Firebase Web SDK** yang terhubung langsung ke database Cloud Firestore yang sama dengan aplikasi Android iCourse.

## Pemisahan Platform
- **Aplikasi Android**: Fokus 100% untuk **Orang Tua** dan **Siswa** (Login Gmail, profil anak, batas waktu belajar, video tutorial Media3, kuis, kelas live).
- **Portal Web (`web-admin/`)**: Fokus 100% untuk **Admin** dan **Guru Terverifikasi**.

## Cara Menjalankan di Browser
1. Masuk ke folder `web-admin/`:
   ```bash
   cd web-admin
   ```
2. Salin file `.env.example` menjadi `.env`, lalu isi `VITE_FIREBASE_API_KEY` dan `VITE_FIREBASE_APP_ID` dari **Firebase Console -> Project Settings -> Web App** pada proyek `gen-lang-client-0926446594`.
3. Install dependensi dan jalankan server lokal:
   ```bash
   npm install
   npm run dev
   ```
4. Buka `http://localhost:5173` di browser dan klik **Masuk dengan Google (Gmail)**.

## Cara Menambahkan Video Tutorial (Bunny Stream / MP4)
1. Login sebagai Admin di Portal Web.
2. Buka tab **Kurikulum & Video Tutorial**.
3. Jika katalog masih kosong, klik tombol **Isi Kurikulum Awal SD 4–6** untuk mengisi struktur TK–SMA (aktif SD 4–6), 3 mapel, dan bab awal secara otomatis.
4. Unggah video Anda ke **Bunny Stream**, salin URL HLS (`https://vz-xxxx.b-cdn.net/<video-id>/playlist.m3u8`) atau URL HTTPS MP4, tempelkan pada kolom **URL Video Tutorial**, lalu klik **Terbitkan Bab & Video**.
5. Video langsung muncul dan dapat diputar di Mode Siswa Android melalui Jetpack Media3 ExoPlayer.
