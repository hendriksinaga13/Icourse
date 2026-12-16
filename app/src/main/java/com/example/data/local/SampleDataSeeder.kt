package com.example.data.local

import java.util.concurrent.TimeUnit

object SampleDataSeeder {
    const val DEMO_PARENT_ID = "user_parent_nadia"
    const val DEMO_ADMIN_ID = "user_admin_rina"
    const val DEMO_TEACHER_DIMAS_ID = "teacher_dimas"

    suspend fun seedIfEmpty(db: IcourseDatabase) {
        if (db.userAndConsentDao().countUsers() > 0) return

        val now = System.currentTimeMillis()
        val oneDayMs = TimeUnit.DAYS.toMillis(1)
        val oneHourMs = TimeUnit.HOURS.toMillis(1)

        // 1. Users (Orang Tua, Guru, Admin)
        db.userAndConsentDao().insertUsers(
            listOf(
                UserEntity(
                    id = DEMO_PARENT_ID,
                    role = UserRole.PARENT.name,
                    fullName = "Ibu Nadia Pratama",
                    email = "nadia.pratama@contoh.id",
                    phone = "0812-8890-4411",
                    parentPin = "1234",
                    timezone = TimezoneId.WIB.name,
                    createdAt = now - 15 * oneDayMs
                ),
                UserEntity(
                    id = "user_teacher_dimas",
                    role = UserRole.TEACHER.name,
                    fullName = "Kak Dimas Saputra, S.Pd.",
                    email = "dimas.guru@icourse.id",
                    phone = "0813-7701-1001",
                    timezone = TimezoneId.WIB.name,
                    createdAt = now - 60 * oneDayMs
                ),
                UserEntity(
                    id = "user_teacher_sari",
                    role = UserRole.TEACHER.name,
                    fullName = "Kak Sari Wulandari, S.Si.",
                    email = "sari.guru@icourse.id",
                    phone = "0813-7701-1002",
                    timezone = TimezoneId.WITA.name,
                    createdAt = now - 55 * oneDayMs
                ),
                UserEntity(
                    id = "user_teacher_budi",
                    role = UserRole.TEACHER.name,
                    fullName = "Kak Budi Hartono, M.Pd.",
                    email = "budi.guru@icourse.id",
                    phone = "0813-7701-1003",
                    timezone = TimezoneId.WIB.name,
                    createdAt = now - 40 * oneDayMs
                ),
                UserEntity(
                    id = "user_teacher_farhan",
                    role = UserRole.TEACHER.name,
                    fullName = "Kak Farhan Malik, S.Pd.",
                    email = "farhan.guru@icourse.id",
                    phone = "0813-7701-1004",
                    timezone = TimezoneId.WIT.name,
                    createdAt = now - 3 * oneDayMs
                ),
                UserEntity(
                    id = DEMO_ADMIN_ID,
                    role = UserRole.ADMIN.name,
                    fullName = "Rina Kusuma (Admin)",
                    email = "admin@icourse.id",
                    phone = "0811-2200-9900",
                    timezone = TimezoneId.WIB.name,
                    createdAt = now - 90 * oneDayMs
                )
            )
        )

        // 2. Parent Consent (awal: belum disetujui agar alur onboarding UU PDP dapat diuji langsung)
        db.userAndConsentDao().upsertParentConsent(
            ParentConsentEntity(
                parentId = DEMO_PARENT_ID,
                pdpAccepted = false,
                pdpAcceptedAt = null,
                termsVersion = "v1.0-2026",
                privacyVersion = "UU-PDP-v1.0",
                defaultPrivateRecordingConsent = true
            )
        )

        // 3. Education Levels (TK - SMA siap di DB, Tahap 1 hanya SD aktif)
        db.curriculumDao().insertEducationLevels(
            listOf(
                EducationLevelEntity("TK", "TK / PAUD", 1, isActive = false),
                EducationLevelEntity("SD", "Sekolah Dasar (SD)", 2, isActive = true),
                EducationLevelEntity("SMP", "Sekolah Menengah Pertama (SMP)", 3, isActive = false),
                EducationLevelEntity("SMA", "Sekolah Menengah Atas (SMA)", 4, isActive = false)
            )
        )

        // 4. Grades (TK A sampai SMA Kelas 12, Tahap 1 aktif SD Kelas 4-6)
        db.curriculumDao().insertGrades(
            listOf(
                GradeEntity("TK_A", "TK", "TK A", -1, isActive = false),
                GradeEntity("TK_B", "TK", "TK B", 0, isActive = false),
                GradeEntity("SD_1", "SD", "SD Kelas 1", 1, isActive = false),
                GradeEntity("SD_2", "SD", "SD Kelas 2", 2, isActive = false),
                GradeEntity("SD_3", "SD", "SD Kelas 3", 3, isActive = false),
                GradeEntity("SD_4", "SD", "SD Kelas 4", 4, isActive = true),
                GradeEntity("SD_5", "SD", "SD Kelas 5", 5, isActive = true),
                GradeEntity("SD_6", "SD", "SD Kelas 6", 6, isActive = true),
                GradeEntity("SMP_7", "SMP", "SMP Kelas 7", 7, isActive = false),
                GradeEntity("SMP_8", "SMP", "SMP Kelas 8", 8, isActive = false),
                GradeEntity("SMP_9", "SMP", "SMP Kelas 9", 9, isActive = false),
                GradeEntity("SMA_10", "SMA", "SMA Kelas 10", 10, isActive = false),
                GradeEntity("SMA_11", "SMA", "SMA Kelas 11", 11, isActive = false),
                GradeEntity("SMA_12", "SMA", "SMA Kelas 12", 12, isActive = false)
            )
        )

        // 5. Subjects (SD 4-6 aktif: Matematika, IPA, Bahasa Indonesia)
        db.curriculumDao().insertSubjects(
            listOf(
                SubjectEntity("SUBJ_SD_MTK", "SD", "Matematika", "math", "#1E78FF", isActive = true),
                SubjectEntity("SUBJ_SD_IPA", "SD", "IPA", "science", "#16A34A", isActive = true),
                SubjectEntity("SUBJ_SD_BIN", "SD", "Bahasa Indonesia", "language", "#FF6B35", isActive = true)
            )
        )

        // 6. Child Profiles (Minim Data sesuai UU PDP: hanya nama panggilan, kelas, avatar, batas waktu)
        db.childProfileDao().insertChildren(
            listOf(
                ChildProfileEntity(
                    id = "child_raka",
                    parentId = DEMO_PARENT_ID,
                    nickname = "Raka",
                    gradeId = "SD_5",
                    avatarKey = "roket",
                    dailyLimitMinutes = 60,
                    dailyUsedMinutes = 25,
                    lastStudyDateIso = "2026-12-15",
                    allowPrivateRecording = true,
                    totalStars = 145,
                    badgesCount = 3
                ),
                ChildProfileEntity(
                    id = "child_alya",
                    parentId = DEMO_PARENT_ID,
                    nickname = "Alya",
                    gradeId = "SD_4",
                    avatarKey = "bintang",
                    dailyLimitMinutes = 45,
                    dailyUsedMinutes = 45, // Untuk uji langsung status batas waktu harian tercapai
                    lastStudyDateIso = "2026-12-15",
                    allowPrivateRecording = true,
                    totalStars = 90,
                    badgesCount = 2
                )
            )
        )

        // 7. Chapters (SD Kelas 4, 5, 6 - Matematika, IPA, Bahasa Indonesia)
        db.curriculumDao().insertChapters(
            listOf(
                ChapterEntity(
                    id = "ch_sd4_mtk_1",
                    gradeId = "SD_4",
                    subjectId = "SUBJ_SD_MTK",
                    orderIndex = 1,
                    title = "Pecahan Senilai & Perbandingan",
                    description = "Mengenal pecahan senilai menggunakan visual kue dan garis bilangan.",
                    videoStreamId = "bunny_sd4_mtk_01",
                    videoDurationSec = 420,
                    summaryContent = "Pecahan senilai diperoleh dengan mengalikan atau membagi pembilang dan penyebut dengan bilangan yang sama (bukan nol). Contoh: 1/2 = 2/4 = 4/8.",
                    isPublished = true
                ),
                ChapterEntity(
                    id = "ch_sd4_ipa_1",
                    gradeId = "SD_4",
                    subjectId = "SUBJ_SD_IPA",
                    orderIndex = 1,
                    title = "Bagian Tubuh Tumbuhan & Fotosintesis",
                    description = "Memahami peran akar, batang, daun, dan proses membuat makanan pada tumbuhan.",
                    videoStreamId = "bunny_sd4_ipa_01",
                    videoDurationSec = 480,
                    summaryContent = "Tumbuhan membuat makanannya sendiri di daun berklorofil melalui fotosintesis dengan bantuan cahaya matahari, air, dan karbon dioksida.",
                    isPublished = true
                ),
                ChapterEntity(
                    id = "ch_sd4_bin_1",
                    gradeId = "SD_4",
                    subjectId = "SUBJ_SD_BIN",
                    orderIndex = 1,
                    title = "Kalimat Transitif & Intransitif",
                    description = "Membedakan kalimat yang memerlukan objek dan yang tidak memerlukan objek.",
                    videoStreamId = "bunny_sd4_bin_01",
                    videoDurationSec = 360,
                    summaryContent = "Kalimat transitif memiliki objek setelah predikat (Alya membaca buku). Kalimat intransitif tidak membutuhkan objek (Raka tersenyum ceria).",
                    isPublished = true
                ),
                ChapterEntity(
                    id = "ch_sd5_mtk_1",
                    gradeId = "SD_5",
                    subjectId = "SUBJ_SD_MTK",
                    orderIndex = 1,
                    title = "Operasi Hitung Pecahan & Desimal",
                    description = "Penjumlahan, pengurangan, dan perkalian pecahan dengan cara mudah.",
                    videoStreamId = "bunny_sd5_mtk_01",
                    videoDurationSec = 510,
                    summaryContent = "Untuk menjumlahkan pecahan berbeda penyebut, samakan penyebutnya terlebih dahulu menggunakan KPK, lalu jumlahkan pembilangnya.",
                    isPublished = true
                ),
                ChapterEntity(
                    id = "ch_sd5_ipa_1",
                    gradeId = "SD_5",
                    subjectId = "SUBJ_SD_IPA",
                    orderIndex = 1,
                    title = "Rantai Makanan & Ekosistem",
                    description = "Mengenal produsen, konsumen, dan pengurai dalam keseimbangan alam.",
                    videoStreamId = "bunny_sd5_ipa_01",
                    videoDurationSec = 450,
                    summaryContent = "Energi mengalir dari produsen (tumbuhan) ke konsumen tingkat I, II, III, lalu diuraikan oleh dekomposer seperti jamur dan bakteri.",
                    isPublished = true
                ),
                ChapterEntity(
                    id = "ch_sd5_bin_1",
                    gradeId = "SD_5",
                    subjectId = "SUBJ_SD_BIN",
                    orderIndex = 1,
                    title = "Menemukan Ide Pokok Paragraf",
                    description = "Cara cepat mengenali kalimat utama dan kalimat penjelas dalam teks bacaan.",
                    videoStreamId = "bunny_sd5_bin_01",
                    videoDurationSec = 390,
                    summaryContent = "Ide pokok adalah gagasan inti yang menjadi dasar pengembangan paragraf, biasanya terletak di awal (deduktif) atau akhir (induktif).",
                    isPublished = true
                ),
                ChapterEntity(
                    id = "ch_sd6_mtk_1",
                    gradeId = "SD_6",
                    subjectId = "SUBJ_SD_MTK",
                    orderIndex = 1,
                    title = "Luas & Keliling Lingkaran",
                    description = "Menggunakan konstanta pi (22/7 atau 3,14) untuk menghitung bangun datar lingkaran.",
                    videoStreamId = "bunny_sd6_mtk_01",
                    videoDurationSec = 540,
                    summaryContent = "Keliling lingkaran = 2 x pi x r, sedangkan Luas lingkaran = pi x r x r. Gunakan 22/7 bila jari-jari kelipatan 7.",
                    isPublished = true
                ),
                ChapterEntity(
                    id = "ch_sd6_ipa_1",
                    gradeId = "SD_6",
                    subjectId = "SUBJ_SD_IPA",
                    orderIndex = 1,
                    title = "Rangkaian Listrik Seri & Paralel",
                    description = "Membandingkan nyala lampu dan kelebihan rangkaian listrik di rumah.",
                    videoStreamId = "bunny_sd6_ipa_01",
                    videoDurationSec = 460,
                    summaryContent = "Pada rangkaian paralel, jika satu lampu padam maka lampu lainnya tetap menyala karena memiliki cabang aliran listrik sendiri.",
                    isPublished = true
                ),
                ChapterEntity(
                    id = "ch_sd6_bin_1",
                    gradeId = "SD_6",
                    subjectId = "SUBJ_SD_BIN",
                    orderIndex = 1,
                    title = "Teks Eksplanasi Ilmiah",
                    description = "Struktur pernyataan umum, deretan penjelas, dan interpretasi fenomena alam.",
                    videoStreamId = "bunny_sd6_bin_01",
                    videoDurationSec = 410,
                    summaryContent = "Teks eksplanasi menjelaskan proses terjadinya suatu fenomena alam atau sosial secara runtut berdasarkan fakta sebab-akibat.",
                    isPublished = true
                )
            )
        )

        // 8. Sample Quiz Questions (siap untuk Tahap 2 Belajar Mandiri)
        db.curriculumDao().insertQuizQuestions(
            listOf(
                QuizQuestionEntity(
                    id = "q_sd5_mtk_1",
                    chapterId = "ch_sd5_mtk_1",
                    orderIndex = 1,
                    questionText = "Hasil dari 1/2 + 1/4 adalah ...",
                    optionA = "2/6",
                    optionB = "3/4",
                    optionC = "2/4",
                    optionD = "1/6",
                    correctIndex = 1,
                    explanationText = "Samakan penyebut menjadi 4: 1/2 = 2/4. Maka 2/4 + 1/4 = 3/4."
                ),
                QuizQuestionEntity(
                    id = "q_sd5_ipa_1",
                    chapterId = "ch_sd5_ipa_1",
                    orderIndex = 1,
                    questionText = "Pada ekosistem sawah, padi berperan sebagai ...",
                    optionA = "Produsen",
                    optionB = "Konsumen tingkat I",
                    optionC = "Konsumen tingkat II",
                    optionD = "Pengurai",
                    correctIndex = 0,
                    explanationText = "Padi adalah tumbuhan hijau yang mampu menghasilkan makanan sendiri melalui fotosintesis sehingga disebut produsen."
                ),
                QuizQuestionEntity(
                    id = "q_sd4_mtk_1",
                    chapterId = "ch_sd4_mtk_1",
                    orderIndex = 1,
                    questionText = "Pecahan yang senilai dengan 2/3 adalah ...",
                    optionA = "4/5",
                    optionB = "3/6",
                    optionC = "4/6",
                    optionD = "2/6",
                    correctIndex = 2,
                    explanationText = "Kalikan pembilang dan penyebut dengan 2: (2x2)/(3x2) = 4/6."
                )
            )
        )

        // 9. Teachers (3 VERIFIED, 1 PENDING untuk uji verifikasi Admin)
        db.userAndConsentDao().insertTeachers(
            listOf(
                TeacherProfileEntity(
                    id = DEMO_TEACHER_DIMAS_ID,
                    userId = "user_teacher_dimas",
                    displayName = "Kak Dimas Saputra, S.Pd.",
                    verificationStatus = "VERIFIED",
                    idCardVerified = true,
                    backgroundCheckVerified = true,
                    educationSummary = "S1 Pendidikan Matematika — UPI Bandung",
                    bio = "6 tahun mengajar SD Kelas 4–6 dengan metode visual menyenangkan dan sabar.",
                    specialtySubjects = "Matematika",
                    hourlyRateIdr = 95000,
                    ratingAvg = 4.9,
                    ratingCount = 128
                ),
                TeacherProfileEntity(
                    id = "teacher_sari",
                    userId = "user_teacher_sari",
                    displayName = "Kak Sari Wulandari, S.Si.",
                    verificationStatus = "VERIFIED",
                    idCardVerified = true,
                    backgroundCheckVerified = true,
                    educationSummary = "S1 Biologi — Universitas Udayana",
                    bio = "Suka mengajak siswa bereksperimen sains sederhana dari benda di sekitar rumah.",
                    specialtySubjects = "IPA",
                    hourlyRateIdr = 90000,
                    ratingAvg = 4.8,
                    ratingCount = 94
                ),
                TeacherProfileEntity(
                    id = "teacher_budi",
                    userId = "user_teacher_budi",
                    displayName = "Kak Budi Hartono, M.Pd.",
                    verificationStatus = "VERIFIED",
                    idCardVerified = true,
                    backgroundCheckVerified = true,
                    educationSummary = "S2 Pendidikan Bahasa — UNJ",
                    bio = "Membantu anak lancar memahami bacaan cerita dan percaya diri menulis paragraf.",
                    specialtySubjects = "Bahasa Indonesia",
                    hourlyRateIdr = 85000,
                    ratingAvg = 4.9,
                    ratingCount = 76
                ),
                TeacherProfileEntity(
                    id = "teacher_farhan",
                    userId = "user_teacher_farhan",
                    displayName = "Kak Farhan Malik, S.Pd.",
                    verificationStatus = "PENDING",
                    idCardVerified = true,
                    backgroundCheckVerified = false,
                    educationSummary = "S1 Pendidikan Matematika — UNM",
                    bio = "Calon pengajar baru bidang Matematika & IPA SD, sedang menunggu verifikasi latar belakang.",
                    specialtySubjects = "Matematika, IPA",
                    hourlyRateIdr = 85000,
                    ratingAvg = 0.0,
                    ratingCount = 0
                )
            )
        )

        // 10. Class Types, Sessions, Bookings
        db.scheduleAndBillingDao().insertClassTypes(
            listOf(
                ClassTypeEntity("PRIVAT", "Kelas Privat (1-on-1)", maxStudents = 1, durationMinutes = 60, basePriceIdr = 120000),
                ClassTypeEntity("KELOMPOK_KECIL", "Kelompok Kecil (Maks 5)", maxStudents = 5, durationMinutes = 60, basePriceIdr = 65000),
                ClassTypeEntity("REGULER", "Kelas Reguler (Maks 15)", maxStudents = 15, durationMinutes = 60, basePriceIdr = 35000)
            )
        )

        db.scheduleAndBillingDao().insertSessions(
            listOf(
                ClassSessionEntity(
                    id = "sess_1",
                    classTypeId = "PRIVAT",
                    gradeId = "SD_5",
                    subjectId = "SUBJ_SD_MTK",
                    teacherId = DEMO_TEACHER_DIMAS_ID,
                    title = "Privat Matematika Kelas 5 — Pecahan & Desimal",
                    startEpochMs = now + 2 * oneDayMs,
                    endEpochMs = now + 2 * oneDayMs + oneHourMs,
                    maxQuota = 1,
                    bookedCount = 1,
                    priceIdr = 120000,
                    meetingProvider = "ZOOM",
                    meetingUrl = "https://zoom.us/j/icourse-demo-01",
                    status = "FULL"
                ),
                ClassSessionEntity(
                    id = "sess_2",
                    classTypeId = "KELOMPOK_KECIL",
                    gradeId = "SD_5",
                    subjectId = "SUBJ_SD_IPA",
                    teacherId = "teacher_sari",
                    title = "Kelompok Kecil IPA Kelas 5 — Ekosistem",
                    startEpochMs = now + 3 * oneDayMs,
                    endEpochMs = now + 3 * oneDayMs + oneHourMs,
                    maxQuota = 5,
                    bookedCount = 2,
                    priceIdr = 65000,
                    meetingProvider = "GOOGLE_MEET",
                    meetingUrl = "https://meet.google.com/ico-urse-demo",
                    status = "OPEN"
                ),
                ClassSessionEntity(
                    id = "sess_3",
                    classTypeId = "REGULER",
                    gradeId = "SD_4",
                    subjectId = "SUBJ_SD_BIN",
                    teacherId = "teacher_budi",
                    title = "Kelas Reguler B. Indonesia Kelas 4 — Kalimat Aktif",
                    startEpochMs = now + 4 * oneDayMs,
                    endEpochMs = now + 4 * oneDayMs + oneHourMs,
                    maxQuota = 15,
                    bookedCount = 6,
                    priceIdr = 35000,
                    meetingProvider = "ZOOM",
                    meetingUrl = "https://zoom.us/j/icourse-demo-03",
                    status = "OPEN"
                )
            )
        )

        db.scheduleAndBillingDao().insertBookings(
            listOf(
                BookingEntity(
                    id = "book_demo_1",
                    sessionId = "sess_1",
                    childId = "child_raka",
                    parentId = DEMO_PARENT_ID,
                    status = "CONFIRMED",
                    holdExpiresAtMs = null,
                    recordingConsent = true,
                    reminderH1Scheduled = true,
                    reminder1hScheduled = true,
                    createdAt = now - oneDayMs
                )
            )
        )

        // 11. Subscription Plans, Subscriptions & Vouchers
        db.scheduleAndBillingDao().insertSubscriptionPlans(
            listOf(
                SubscriptionPlanEntity("BULANAN", "Belajar Mandiri Bulanan", 30, 79000, "icourse_sub_monthly"),
                SubscriptionPlanEntity("SEMESTER", "Belajar Mandiri Semester (6 Bulan)", 180, 399000, "icourse_sub_semester")
            )
        )

        db.scheduleAndBillingDao().insertSubscriptions(
            listOf(
                SubscriptionEntity(
                    id = "sub_raka_active",
                    parentId = DEMO_PARENT_ID,
                    childId = "child_raka",
                    planId = "SEMESTER",
                    status = "ACTIVE",
                    startEpochMs = now - 10 * oneDayMs,
                    endEpochMs = now + 170 * oneDayMs,
                    paymentChannel = "PLAY_BILLING"
                )
            )
        )

        db.scheduleAndBillingDao().insertVouchers(
            listOf(
                VoucherEntity("BELAJAR20", "PERCENT", 20, 50000, 100, 14, now + 60 * oneDayMs, isActive = true),
                VoucherEntity("HEMAT25K", "FIXED", 25000, 100000, 50, 8, now + 60 * oneDayMs, isActive = true)
            )
        )

        // 12. FAQ & Initial Safety Report
        db.supportDao().insertFaqItems(
            listOf(
                FaqItemEntity(
                    id = "faq_1",
                    category = "Privasi & UU PDP",
                    question = "Data anak apa saja yang disimpan oleh icourse?",
                    answer = "Sesuai UU Pelindungan Data Pribadi (UU PDP), icourse menerapkan minimasi data: hanya nama panggilan, jenjang/kelas, avatar ilustrasi, dan progres belajar. Kami tidak meminta NIK, alamat rumah, ataupun menampilkan iklan.",
                    orderIndex = 1
                ),
                FaqItemEntity(
                    id = "faq_2",
                    category = "Keamanan Anak",
                    question = "Apakah guru bisa mengirim pesan pribadi ke anak?",
                    answer = "Tidak. Tidak ada fitur pesan pribadi (DM) dengan anak di icourse. Catatan perkembangan dari guru hanya dikirim ke dasbor Orang Tua, dan kelas privat dapat dipantau atau direkam dengan persetujuan orang tua.",
                    orderIndex = 2
                ),
                FaqItemEntity(
                    id = "faq_3",
                    category = "Batas Waktu Belajar",
                    question = "Bagaimana cara kerja batas waktu belajar harian?",
                    answer = "Orang tua dapat mengatur durasi belajar harian per anak (15–120 menit). Saat kuota harian tercapai, Mode Siswa akan menampilkan pengingat istirahat dan hanya dapat dibuka/direset menggunakan PIN Orang Tua.",
                    orderIndex = 3
                ),
                FaqItemEntity(
                    id = "faq_4",
                    category = "Jadwal & Refund",
                    question = "Kapan batas maksimal mengubah atau membatalkan kelas online?",
                    answer = "Perubahan jadwal atau pembatalan kelas online dapat dilakukan maksimal 24 jam sebelum kelas dimulai. Jika guru berhalangan, orang tua berhak atas penggantian jadwal gratis atau refund penuh.",
                    orderIndex = 4
                ),
                FaqItemEntity(
                    id = "faq_5",
                    category = "Pembayaran",
                    question = "Bagaimana metode pembayaran sesuai aturan Google Play?",
                    answer = "Langganan Belajar Mandiri (bulanan & semester) menggunakan Google Play Billing / App Store IAP, sedangkan pemesanan kelas live tatap muka daring mendukung Midtrans/Xendit (QRIS, VA, E-Wallet).",
                    orderIndex = 5
                )
            )
        )

        db.supportDao().insertSafetyReports(
            listOf(
                SafetyReportEntity(
                    id = "rep_demo_1",
                    reporterUserId = DEMO_PARENT_ID,
                    reporterRole = UserRole.PARENT.name,
                    category = "MATERI",
                    description = "Saran penambahan latihan soal cerita pecahan untuk SD Kelas 5.",
                    status = "DITINJAU",
                    createdAt = now - 2 * oneDayMs
                )
            )
        )
    }
}
