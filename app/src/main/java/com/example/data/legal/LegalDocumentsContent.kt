package com.example.data.legal

import java.net.URLEncoder

enum class LegalDocumentTab {
    SUMMARY,
    TERMS,
    PRIVACY
}

data class LegalArticle(
    val number: Int,
    val title: String,
    val summary: String,
    val paragraphs: List<String>
)

data class DataMinimizationItem(
    val dataType: String,
    val collected: Boolean,
    val purposeOrReason: String
)

data class SupportTopic(
    val id: String,
    val label: String,
    val description: String,
    val slaLabel: String,
    val defaultMessageTemplate: String
)

object LegalDocumentsContent {
    const val COMPANY_NAME = "PT Ika Course Edukasi Nusantara"
    const val BRAND_NAME = "iCourse (Ika Course)"
    const val DPO_EMAIL = "privasi@ikacourse.id"
    const val SUPPORT_EMAIL = "bantuan@ikacourse.id"
    const val CS_WHATSAPP_NUMBER = "6281122009900"
    const val CS_WHATSAPP_DISPLAY = "+62 811-2200-9900"
    const val CS_OPERATING_HOURS = "Senin–Minggu, 07.00–21.00 WIB"
    const val TERMS_VERSION = "ToS-v2.0-2026"
    const val PRIVACY_VERSION = "UU-PDP-v2.0-2026"
    const val EFFECTIVE_DATE_LABEL = "16 Desember 2026"

    val supportTopics: List<SupportTopic> = listOf(
        SupportTopic(
            id = "KEAMANAN_ANAK",
            label = "Keamanan Anak (Darurat)",
            description = "Laporan perilaku tidak pantas, dugaan pelanggaran privasi anak, atau kendala mendesak pada Mode Siswa / sesi kelas.",
            slaLabel = "Respons < 15 menit (Prioritas Darurat)",
            defaultMessageTemplate = "Saya ingin melaporkan atau berkonsultasi mengenai keamanan anak di platform icourse."
        ),
        SupportTopic(
            id = "KELAS_LIVE",
            label = "Kelas Live & Reschedule",
            description = "Bantuan tautan Zoom/Google Meet, perubahan jadwal 24 jam, atau guru berhalangan.",
            slaLabel = "Respons < 1 jam",
            defaultMessageTemplate = "Saya membutuhkan bantuan terkait jadwal kelas live, pengingat, atau tautan pertemuan."
        ),
        SupportTopic(
            id = "PEMBAYARAN",
            label = "Pembayaran, Voucher & Refund",
            description = "Konfirmasi checkout Midtrans/Xendit, Google Play Billing, voucher promo, dan pengembalian dana.",
            slaLabel = "Respons < 2 jam",
            defaultMessageTemplate = "Saya memerlukan pengecekan transaksi pembayaran, kode voucher, atau status refund."
        ),
        SupportTopic(
            id = "TEKNIS",
            label = "Teknis Video & Aplikasi",
            description = "Pemutaran video pembelajaran, kuis, PIN Orang Tua, atau konversi zona waktu WIB/WITA/WIT.",
            slaLabel = "Respons < 2 jam",
            defaultMessageTemplate = "Saya mengalami kendala teknis pada pemutaran materi video, kuis, atau akun."
        ),
        SupportTopic(
            id = "HAK_PDP",
            label = "Hak Subjek Data UU PDP",
            description = "Tindak lanjut permintaan ekspor salinan data, perbaikan data, penghapusan profil anak, atau pencabutan izin rekaman.",
            slaLabel = "Diproses maks. 3×24 jam",
            defaultMessageTemplate = "Saya ingin menindaklanjuti permintaan Hak Subjek Data UU PDP untuk akun keluarga saya."
        )
    )

    val childDataMinimizationMatrix: List<DataMinimizationItem> = listOf(
        DataMinimizationItem(
            dataType = "Nama Panggilan Anak",
            collected = true,
            purposeOrReason = "Menyapa anak di Mode Siswa dan identifikasi di kelas tanpa memerlukan nama resmi lengkap / akta."
        ),
        DataMinimizationItem(
            dataType = "Jenjang & Kelas (TK–SMA / aktif awal SD 4–6)",
            collected = true,
            purposeOrReason = "Menyajikan materi video, rangkuman, kuis, dan jadwal kelas live yang sesuai tingkat belajar anak."
        ),
        DataMinimizationItem(
            dataType = "Avatar Ilustrasi Pilihan",
            collected = true,
            purposeOrReason = "Personalisasi ramah anak yang menggantikan kebutuhan unggah foto wajah anak."
        ),
        DataMinimizationItem(
            dataType = "Batas Waktu Harian & Izin Rekaman Privat",
            collected = true,
            purposeOrReason = "Menegakkan kontrol layar oleh Orang Tua dan mengaktifkan persetujuan opt-in rekaman kelas privat."
        ),
        DataMinimizationItem(
            dataType = "Progres Belajar (Video, Rangkuman, Kuis, Bintang, Lencana)",
            collected = true,
            purposeOrReason = "Menampilkan laporan pencapaian belajar serta catatan perkembangan guru kepada Orang Tua."
        ),
        DataMinimizationItem(
            dataType = "NIK / Nomor KK / Akta Kelahiran Anak",
            collected = false,
            purposeOrReason = "Tidak diperlukan untuk pembelajaran dan ditolak oleh prinsip minimasi data UU PDP."
        ),
        DataMinimizationItem(
            dataType = "Alamat Rumah Lengkap & Sekolah Asal",
            collected = false,
            purposeOrReason = "Semua sesi berlangsung daring sehingga lokasi fisik anak tidak pernah diminta."
        ),
        DataMinimizationItem(
            dataType = "Foto Wajah / Video Profil Anak",
            collected = false,
            purposeOrReason = "Profil anak menggunakan avatar ilustrasi bawaan guna mencegah paparan biometrik/visual publik."
        ),
        DataMinimizationItem(
            dataType = "Nomor Telepon / WhatsApp Pribadi Anak",
            collected = false,
            purposeOrReason = "Seluruh komunikasi resmi & pengingat kelas hanya dikirim ke kontak Orang Tua/Wali."
        ),
        DataMinimizationItem(
            dataType = "Lokasi GPS / Pelacakan Latar Belakang",
            collected = false,
            purposeOrReason = "Pengaturan zona waktu (WIB/WITA/WIT) dipilih secara manual oleh Orang Tua tanpa GPS."
        ),
        DataMinimizationItem(
            dataType = "Profil Iklan / Pelacak Pihak Ketiga (Ad SDK)",
            collected = false,
            purposeOrReason = "icourse 100% bebas iklan pihak ketiga dan tidak pernah menjual data anak ke broker data."
        )
    )

    val termsOfServiceArticles: List<LegalArticle> = listOf(
        LegalArticle(
            number = 1,
            title = "Pasal 1 — Definisi, Ruang Lingkup Layanan, & 4 Peran",
            summary = "Menjelaskan penyelenggara PT icourse Edukasi Nusantara, cakupan kurikulum TK–SMA (aktif awal SD Kelas 4–6), dan 4 peran pengguna.",
            paragraphs = listOf(
                "1.1 Platform icourse diselenggarakan oleh $COMPANY_NAME untuk menyediakan layanan bimbingan belajar daring yang aman bagi anak di Indonesia mencakup modul Belajar Mandiri dan Kelas Live Online.",
                "1.2 Skema platform dirancang untuk jenjang TK hingga SMA (TK, SD, SMP, SMA), dengan ketersediaan awal terfokus pada SD Kelas 4–6 untuk mata pelajaran Matematika, IPA, dan Bahasa Indonesia yang dapat diperluas oleh Admin seiring aktivasi kurikulum.",
                "1.3 Aplikasi memiliki 4 peran resmi: Orang Tua (pengelola akun, pembayaran, persetujuan privasi, dan pemantauan), Siswa (Mode Siswa aman tanpa iklan dan tanpa pembelian), Guru (pengajar terverifikasi), dan Admin (verifikasi guru, moderasi keamanan, CMS kurikulum, & operasional)."
            )
        ),
        LegalArticle(
            number = 2,
            title = "Pasal 2 — Akun Orang Tua, PIN Keamanan, & Pengawasan",
            summary = "Akun utama wajib dikelola oleh Orang Tua/Wali berusia cakap hukum dan dilindungi PIN 4 digit.",
            paragraphs = listOf(
                "2.1 Pendaftaran, persetujuan hukum (UU PDP), dan seluruh transaksi keuangan pada aplikasi hanya boleh dilakukan oleh Orang Tua atau Wali sah dari peserta didik.",
                "2.2 Orang Tua wajib menjaga kerahasiaan PIN Keamanan 4 digit. PIN digunakan untuk mengunci jalan keluar dari Mode Siswa serta mereset kuota waktu belajar harian apabila batas waktu anak telah tercapai.",
                "2.3 Orang Tua bertanggung jawab menjaga keakuratan alamat email, nomor WhatsApp aktif untuk pengingat jadwal, serta pilihan zona waktu (WIB, WITA, atau WIT)."
            )
        ),
        LegalArticle(
            number = 3,
            title = "Pasal 3 — Standar Keamanan Anak (0 Iklan & 0 DM)",
            summary = "Menjamin ruang belajar bebas iklan, bebas transaksi, bebas pesan pribadi ke anak, dan pengawasan batas waktu.",
            paragraphs = listOf(
                "3.1 Mode Siswa dirancang 100% bebas iklan komersial pihak ketiga, bebas tautan pembelian dalam aplikasi, dan bebas fitur pesan pribadi (Direct Message/DM) antar pengguna maupun antara guru dengan anak.",
                "3.2 Seluruh catatan perkembangan pembelajaran dari guru dikirim secara satu arah melalui sistem resmi icourse hanya ke Dasbor Orang Tua.",
                "3.3 Fitur pembatas waktu belajar harian (15–120 menit) otomatis menghentikan akses modul ketika kuota terpenuhi hingga direset oleh Orang Tua menggunakan PIN."
            )
        ),
        LegalArticle(
            number = 4,
            title = "Pasal 4 — Verifikasi Identitas Guru & Kode Etik Pengajar",
            summary = "Hanya guru berstatus TERVERIFIKASI (KTP & latar belakang) yang boleh membuka kelas live.",
            paragraphs = listOf(
                "4.1 Setiap pengajar wajib menyelesaikan proses verifikasi identitas resmi (KTP) dan pemeriksaan latar belakang sebelum statusnya disetujui Admin menjadi VERIFIED.",
                "4.2 Guru dengan status PENDING atau REJECTED secara teknis diblokir dari pembukaan jadwal kelas live baru maupun daftar pencarian kelas Orang Tua.",
                "4.3 Guru wajib menjaga tutur kata ramah anak, tidak meminta kontak pribadi siswa/orang tua di luar platform, serta menyampaikan catatan perkembangan secara objektif melalui Panel Guru."
            )
        ),
        LegalArticle(
            number = 5,
            title = "Pasal 5 — Langganan Belajar Mandiri & Pembayaran Toko Aplikasi",
            summary = "Bab 1 tersedia gratis untuk uji coba; langganan Bulanan/Semester diproses melalui Google Play Billing / Apple IAP.",
            paragraphs = listOf(
                "5.1 Setiap mata pelajaran menyediakan Bab 1 sebagai materi Coba Gratis (Video, Rangkuman, Kuis Berpembahasan). Akses penuh seluruh bab memerlukan langganan Bulanan atau Semester per profil anak.",
                "5.2 Sesuai kebijakan distribusi aplikasi seluler, langganan konten digital Belajar Mandiri diproses melalui saluran Google Play Billing / Apple App Store IAP pada Dasbor Orang Tua dan mendukung kode voucher promo yang sah.",
                "5.3 Pembatalan perpanjangan langganan dapat dilakukan kapan saja oleh Orang Tua tanpa memengaruhi data riwayat belajar yang sudah tercatat."
            )
        ),
        LegalArticle(
            number = 6,
            title = "Pasal 6 — Kelas Live Online, Tahan Slot 15 Menit, & Zona Waktu",
            summary = "Mengatur format Privat/Kelompok Kecil/Reguler, penahanan kursi 15 menit, checkout Midtrans/Xendit, dan waktu lokal.",
            paragraphs = listOf(
                "6.1 Kelas Live Online tersedia dalam 3 jenis layanan: Privat (1 siswa), Kelompok Kecil (maksimal 5 siswa), dan Kelas Reguler (maksimal 15 siswa) melalui tautan Zoom atau Google Meet.",
                "6.2 Saat Orang Tua memilih jadwal kelas live, kursi ditahan sementara (status HELD) selama maksimal 15 menit. Bila pembayaran melalui Midtrans atau Xendit (QRIS, Virtual Account, E-Wallet) tidak diselesaikan sebelum waktu habis, kursi otomatis dilepas kembali.",
                "6.3 Seluruh jadwal kelas dikonversi secara akurat ke zona waktu pilihan Orang Tua (WIB/UTC+7, WITA/UTC+8, atau WIT/UTC+9) dan mendukung pengingat otomatis H-1 serta 1 jam sebelum sesi dimulai."
            )
        ),
        LegalArticle(
            number = 7,
            title = "Pasal 7 — Perubahan Jadwal (Reschedule) & Pengembalian Dana",
            summary = "Batas perubahan/pembatalan oleh Orang Tua minimal 24 jam sebelum sesi; guru berhalangan mendapat reschedule gratis atau refund 100%.",
            paragraphs = listOf(
                "7.1 Orang Tua dapat melakukan perubahan jadwal (reschedule) atau pembatalan pesanan disertai pengembalian dana penuh (100%) selambat-lambatnya 24 jam sebelum waktu mulai sesi.",
                "7.2 Permintaan reschedule atau pembatalan kurang dari 24 jam sebelum sesi dimulai tidak dapat diproses secara normal demi menghormati alokasi waktu pengajar.",
                "7.3 Pengecualian penuh berlaku apabila sesi ditandai Guru Berhalangan (TEACHER_UNAVAILABLE): batasan 24 jam otomatis ditiadakan sehingga Orang Tua berhak memilih reschedule gratis ke sesi pengganti atau membatalkan pesanan dengan refund penuh 100%."
            )
        ),
        LegalArticle(
            number = 8,
            title = "Pasal 8 — Kekayaan Intelektual & Pelaporan Pelanggaran",
            summary = "Materi pembelajaran dilindungi hak cipta; tersedia Tombol Lapor berprioritas untuk kendala dan keamanan.",
            paragraphs = listOf(
                "8.1 Seluruh video pembelajaran, rangkuman, bank soal pembahasan, ilustrasi, dan kode perangkat lunak icourse merupakan kekayaan intelektual milik $COMPANY_NAME dan hanya berlisensi untuk penggunaan belajar pribadi non-komersial.",
                "8.2 Pengguna dapat mengirimkan laporan kendala teknis, materi, pembayaran, perilaku guru, maupun dugaan insiden keamanan anak melalui fitur Tombol Lapor yang menghasilkan nomor tiket resmi dan ditangani oleh tim moderasi Admin."
            )
        ),
        LegalArticle(
            number = 9,
            title = "Pasal 9 — Hukum yang Berlaku & Perubahan Syarat Layanan",
            summary = "Tunduk pada hukum Negara Republik Indonesia dengan pemberitahuan jelas bila ada pembaruan versi.",
            paragraphs = listOf(
                "9.1 Syarat Layanan ini diatur dan ditafsirkan berdasarkan hukum yang berlaku di Negara Kesatuan Republik Indonesia.",
                "9.2 Apabila terjadi pembaruan materiil pada Syarat Layanan atau Kebijakan Privasi, icourse akan menampilkan versi dokumen terbaru pada Dasbor Orang Tua dan meminta konfirmasi persetujuan ulang sebelum keberlakuan efektif perubahan tersebut."
            )
        )
    )

    val privacyPolicyPdpArticles: List<LegalArticle> = listOf(
        LegalArticle(
            number = 1,
            title = "Pasal 1 — Identitas Pengendali Data & Kontak PPDP (DPO)",
            summary = "Menetapkan PT icourse Edukasi Nusantara sebagai Pengendali Data Pribadi beserta kanal resmi Petugas Pelindung Data Pribadi.",
            paragraphs = listOf(
                "1.1 Pengendali Data Pribadi untuk aplikasi icourse adalah $COMPANY_NAME yang beroperasi sesuai Undang-Undang Nomor 27 Tahun 2022 tentang Pelindungan Data Pribadi (UU PDP).",
                "1.2 Pertanyaan privasi, konsultasi kepatuhan, maupun pelaksanaan hak subjek data dapat ditujukan ke Petugas Pelindung Data Pribadi (PPDP / Data Protection Officer) melalui email $DPO_EMAIL atau CS WhatsApp resmi $CS_WHATSAPP_DISPLAY ($CS_OPERATING_HOURS)."
            )
        ),
        LegalArticle(
            number = 2,
            title = "Pasal 2 — Dasar Pemrosesan & Persetujuan Orang Tua (Pasal 20 & 25 UU PDP)",
            summary = "Data anak merupakan Data Pribadi Spesifik; pemrosesan hanya berjalan setelah persetujuan eksplisit Orang Tua/Wali.",
            paragraphs = listOf(
                "2.1 Berdasarkan Pasal 25 UU PDP, pemrosesan data pribadi anak wajib mendapat persetujuan eksplisit dari Orang Tua atau Wali anak yang sah serta memperhatikan kepentingan terbaik bagi anak.",
                "2.2 icourse memberlakukan Gerbang Persetujuan UU PDP sebelum pengguna dapat mengakses fitur aplikasi apa pun, mencatat versi dokumen yang disetujui ($PRIVACY_VERSION / $TERMS_VERSION), waktu persetujuan, serta preferensi izin rekaman kelas privat."
            )
        ),
        LegalArticle(
            number = 3,
            title = "Pasal 3 — Prinsip Minimasi Data Anak",
            summary = "Hanya nama panggilan, kelas, avatar ilustrasi, batas waktu, dan progres belajar yang dikumpulkan; nol NIK/foto/GPS/iklan.",
            paragraphs = listOf(
                "3.1 Sesuai asas keterbatasan dan kebutuhan spesifik UU PDP, icourse membatasi data anak hanya pada: nama panggilan, jenjang/kelas, avatar ilustrasi, batas waktu harian, preferensi izin rekaman privat, dan progres belajar.",
                "3.2 icourse tidak pernah meminta maupun menyimpan NIK anak, nomor Kartu Keluarga, akta lahir, alamat rumah, foto wajah, nomor telepon anak, data GPS real-time, maupun pengenal iklan pihak ketiga."
            )
        ),
        LegalArticle(
            number = 4,
            title = "Pasal 4 — Tujuan Pemrosesan Data Pribadi",
            summary = "Menjelaskan secara spesifik tujuan sah penggunaan data Orang Tua, Anak, dan Guru di platform.",
            paragraphs = listOf(
                "4.1 Data Orang Tua (nama, email, nomor WhatsApp, zona waktu, PIN terenkripsi) digunakan untuk pengelolaan akun keluarga, pengiriman notifikasi jadwal H-1 & 1 jam, transaksi langganan/kelas live, serta penanganan laporan atau permintaan hak privasi.",
                "4.2 Data Guru (profil pendidikan, status verifikasi KTP/latar belakang, jadwal, absensi, ulasan, dan rekening pencairan honor) diproses untuk verifikasi keamanan pengajar, penyediaan katalog kelas terverifikasi, dan pencairan honor resmi.",
                "4.3 Data Anak digunakan semata-mata untuk menyajikan materi belajar, menghitung bintang/lencana gamifikasi, membatasi durasi layar harian, dan meneruskan catatan perkembangan satu arah dari guru ke Orang Tua."
            )
        ),
        LegalArticle(
            number = 5,
            title = "Pasal 5 — Kebijakan Pemantauan & Rekaman Kelas Privat (Opt-In)",
            summary = "Rekaman kelas privat hanya aktif apabila diizinkan secara eksplisit oleh Orang Tua dan dapat dicabut sewaktu-waktu.",
            paragraphs = listOf(
                "5.1 Untuk keperluan keamanan anak pada sesi Kelas Privat (1-on-1), Orang Tua dapat mengaktifkan atau menonaktifkan izin rekaman secara terpisah pada setiap profil anak maupun pada saat checkout kelas.",
                "5.2 Pencabutan izin rekaman dapat dilakukan kapan saja langsung melalui pengaturan profil anak atau lewat Portal Hak Subjek Data UU PDP (menu Cabut Persetujuan Rekaman) yang berlaku seketika untuk sesi mendatang."
            )
        ),
        LegalArticle(
            number = 6,
            title = "Pasal 6 — Pemroses Data Pihak Ketiga & Larangan Penjualan Data",
            summary = "Mengungkap mitra infrastruktur (Bunny Stream, Zoom/Meet, Midtrans/Xendit, Play Billing) dan menegaskan larangan komersialisasi data.",
            paragraphs = listOf(
                "6.1 icourse hanya bekerja sama dengan mitra pemrosesan data teknis yang terikat kewajiban kerahasiaan sesuai fungsinya: infrastruktur streaming video edukasi (Bunny Stream), ruang pertemuan daring (Zoom / Google Meet), serta mitra pembayaran berizin (Google Play Billing, Apple IAP, Midtrans, dan Xendit).",
                "6.2 Kami tidak pernah menjual, menyewakan, mempertukarkan, atau membuka data pribadi Orang Tua maupun Anak kepada pengiklan, broker data, atau pihak ketiga non-esensial."
            )
        ),
        LegalArticle(
            number = 7,
            title = "Pasal 7 — Masa Retensi & Pemusnahan Data",
            summary = "Menjelaskan berapa lama data disimpan dan komitmen penghapusan/pemusnahan pasca permintaan Orang Tua.",
            paragraphs = listOf(
                "7.1 Data profil anak dan progres belajar disimpan selama akun aktif agar riwayat bintang, lencana, dan catatan perkembangan tetap tersedia bagi Orang Tua.",
                "7.2 Rekaman keamanan kelas privat (jika diizinkan) disimpan terbatas paling lama 30 hari kalender kecuali sedang dalam penyelidikan tiket keamanan resmi.",
                "7.3 Catatan transaksi pembayaran dan pencairan honor disimpan sesuai kewajiban hukum perpajakan/akuntansi di Indonesia (minimal 5 tahun), sedangkan profil anak yang dimohonkan penghapusan akan segera dinonaktifkan dan dijadwalkan untuk pemusnahan permanen."
            )
        ),
        LegalArticle(
            number = 8,
            title = "Pasal 8 — Keamanan Teknis & Notifikasi Insiden 3×24 Jam (Pasal 46 UU PDP)",
            summary = "Komitmen pengendalian akses berbasis peran, PIN pelindung anak, dan pemberitahuan kegagalan pelindungan data maks. 3×24 jam.",
            paragraphs = listOf(
                "8.1 icourse menerapkan pemisahan hak akses ketat antar 4 peran, validasi gerbang PIN Orang Tua sebelum perubahan izin waktu atau keluar dari Mode Siswa, pencatatan transaksi berintegritas, serta prinsip zero-trust untuk status guru sebelum terverifikasi.",
                "8.2 Sesuai Pasal 46 UU PDP, apabila terjadi kegagalan pelindungan data pribadi, icourse wajib menyampaikan pemberitahuan tertulis kepada Orang Tua terdampak dan lembaga berwenang selambat-lambatnya 3×24 jam sejak insiden teridentifikasi."
            )
        ),
        LegalArticle(
            number = 9,
            title = "Pasal 9 — Hak Subjek Data Orang Tua & Anak (Pasal 5–13 UU PDP)",
            summary = "Menjamin hak akses, salinan/ekspor data, perbaikan, penghapusan profil anak, dan penarikan persetujuan langsung di dalam aplikasi.",
            paragraphs = listOf(
                "9.1 Sesuai Pasal 5 sampai dengan Pasal 13 UU PDP, Orang Tua berhak atas: (a) informasi kejelasan pemrosesan data, (b) akses dan ekspor salinan data pribadi keluarga dalam format ringkas yang mudah dibaca, (c) perbaikan data yang tidak akurat, (d) penghapusan profil anak dan pemusnahan data, serta (e) pencabutan persetujuan pemrosesan seperti izin rekaman kelas privat.",
                "9.2 Seluruh hak tersebut dapat diajukan langsung melalui Portal Hak Subjek Data UU PDP di tab Keamanan & Bantuan atau melalui email $DPO_EMAIL."
            )
        ),
        LegalArticle(
            number = 10,
            title = "Pasal 10 — Saluran Pengaduan & Penyelesaian Sengketa Privasi",
            summary = "Menjelaskan prosedur pengaduan berprioritas darurat dan hak penyelesaian sengketa sesuai UU PDP.",
            paragraphs = listOf(
                "10.1 Setiap laporan dugaan pelanggaran privasi atau keamanan anak yang masuk melalui Tombol Lapor kategori Keamanan Anak otomatis berprioritas DARURAT dengan target respons di bawah 15 menit.",
                "10.2 Apabila penyelesaian internal melalui PPDP ($DPO_EMAIL) belum memuaskan, Orang Tua berhak menempuh mekanisme penyelesaian sengketa atau menyampaikan pengaduan resmi kepada lembaga pengawas pelindungan data pribadi Republik Indonesia."
            )
        )
    )
}

object SupportContactHelper {
    fun priorityForCategory(category: String): String = when (category.uppercase()) {
        "KEAMANAN_ANAK" -> "DARURAT"
        "GURU", "PEMBAYARAN" -> "TINGGI"
        else -> "NORMAL"
    }

    fun slaForCategory(category: String): String = when (category.uppercase()) {
        "KEAMANAN_ANAK" -> "Target respons < 15 menit (Prioritas Darurat)"
        "GURU", "PEMBAYARAN" -> "Target respons < 2 jam (Prioritas Tinggi)"
        else -> "Target respons < 1×24 jam (Prioritas Normal)"
    }

    fun generateTicketCode(uniqueToken: String): String {
        val cleaned = uniqueToken.uppercase().filter { it.isLetterOrDigit() }.take(4).padEnd(4, '0')
        return "ICR-2026-$cleaned"
    }

    fun normalizeWhatsAppNumber(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        return when {
            digits.startsWith("0") && digits.length >= 9 -> "62" + digits.drop(1)
            digits.isNotEmpty() -> digits
            else -> LegalDocumentsContent.CS_WHATSAPP_NUMBER
        }
    }

    fun buildDirectWhatsAppUri(rawPhone: String, message: String): String {
        val normalized = normalizeWhatsAppNumber(rawPhone)
        val encoded = URLEncoder.encode(message, "UTF-8").replace("+", "%20")
        return "https://wa.me/$normalized?text=$encoded"
    }

    fun buildWhatsAppSupportUri(
        topic: SupportTopic,
        userName: String,
        roleLabel: String = "Orang Tua",
        timezone: String,
        referenceCode: String? = null,
        extraDetail: String? = null,
        overridePhoneNumber: String? = null
    ): String {
        val builder = StringBuilder()
        builder.append("Halo CS ${LegalDocumentsContent.BRAND_NAME}, saya butuh bantuan.\n")
        builder.append("• Topik: ${topic.label}\n")
        builder.append("• Nama: ${userName.ifBlank { "Orang Tua iCourse" }} ($roleLabel)\n")
        builder.append("• Zona Waktu: ${timezone.ifBlank { "WIB" }}\n")
        if (!referenceCode.isNullOrBlank()) {
            builder.append("• Kode Tiket / Referensi: ${referenceCode.trim()}\n")
        }
        val detailText = extraDetail?.trim()?.takeIf { it.isNotEmpty() } ?: topic.defaultMessageTemplate
        builder.append("• Pesan: $detailText")

        val targetPhone = overridePhoneNumber?.takeIf { it.isNotBlank() }
            ?: LegalDocumentsContent.CS_WHATSAPP_NUMBER
        return buildDirectWhatsAppUri(targetPhone, builder.toString())
    }
}
